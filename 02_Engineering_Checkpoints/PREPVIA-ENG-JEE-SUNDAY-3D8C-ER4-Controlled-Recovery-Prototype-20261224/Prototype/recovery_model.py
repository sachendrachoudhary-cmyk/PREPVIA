"""ER4 isolated reference model. No Room/Android, no file/network/database writes.
Real target descriptors are read-only; all positive transitions require SYNTH: IDs
and independently supplied test-only fixture evidence. Not an implementation patch.
"""
from dataclasses import dataclass, asdict, replace
from hashlib import sha256
import json, threading, copy
from types import MappingProxyType

def canonical(x):
    return json.dumps(x, sort_keys=True, ensure_ascii=False,separators=(",",":")).encode()
def digest(x): return sha256(canonical(x)).hexdigest().upper()
def require(ok, message):
    if not ok: raise ValueError(message)
def parse_records(payload):
    return tuple(sorted((canonical(x).decode() for x in payload)))
def catalog_register(provider_records, authority_records):
    # Providers are versioned static metadata only; no database input or published-count predicate.
    expected={x["ER3Register"]["AssessmentID"]:x for x in authority_records}
    require(len(expected)==len(authority_records)==31, "Authority identity count")
    expected_paths={x["ER3Register"]["SeedSourcePath"] for x in authority_records}
    require(set(provider_records)==expected_paths and len(expected_paths)==4,"Provider set mismatch")
    supplied=[x for path,rs in provider_records.items() for x in rs
              if x["ER3Register"]["SeedSourcePath"]==path]
    require(sum(len(v) for v in provider_records.values())==len(supplied)==31,"Provider membership mismatch")
    actual={x["ER3Register"]["AssessmentID"]:x for x in supplied}
    require(len(actual)==31 and set(actual)==set(expected),"Duplicate/missing target")
    require(all(canonical(actual[k])==canonical(expected[k]) for k in expected),"Pinned descriptor changed")
    require(sum(x["ER3Register"]["CanonicalSubject"]=="subj_chem" for x in supplied)==18 and
            sum(x["ER3Register"]["CanonicalSubject"]=="subj_bio" for x in supplied)==13,"Subject identity")
    records=parse_records(supplied)
    # Immutable tuple of serialized metadata, not live AssessmentDefinitionEntity or executable rows.
    return records,digest(records)
def real_held(record):
    r=record["ER3Register"];p=record["Accepted7PPlanningRecord"]
    require(r["CurrentProposedCatalogState"]=="HELD" and r["StaticExam"]=="NEET","Real state changed")
    require(r["ActualReleaseApproved"]=="False" and r["Activated"]=="False" and r["ReleaseEligibleCount"]==0
            and r["NewSessionAuthorized"] is False and r["NewCapacityCredited"]=="0","Unauthorized prior state")
    require(p["EffectiveReleaseEligibleCount"]==0 and p["CapacityCredit"]==0 and not p["Activated"],"Prior plan changed")
    reasons=["AUTHORITY_MISSING_OR_STALE","ORIGIN_RIGHTS_HOLD","TEACHER_APPROVAL_HOLD",
             "ACADEMIC_RELEASE_HOLD","REGRESSION_OR_ISOLATION_HOLD","PUBLICATION_NOT_AUTHORIZED"]
    if int(r["MinimumTechnicalShortfallStillOpen"]): reasons+=["COUNT_OR_MARKS_MISMATCH"]
    if r["LegacyMappingHeld"]:reasons+=["MAPPING_HOLD"]
    if p["LinkedExceptionIDs"]:reasons+=["UNRESOLVED_EXCEPTION"]
    extra={"HOLD_EXACT_BATCH_CAPACITY":"EXACT_BATCH_SCOPE_HOLD","HOLD_PERSONALIZED_MODE":"PERSONALIZED_MODE_HOLD",
           "HOLD_ROUTE":"EXAM_ROUTE_HOLD","HOLD_PYQ_PROVENANCE":"PYQ_EXACT_AUTHENTICATION_HOLD",
           "HOLD_FULL_SYLLABUS_COVERAGE":"GRAND_COVERAGE_HOLD"}
    if r["HistoricalDispositionPreserved"] in extra:reasons.append(extra[r["HistoricalDispositionPreserved"]])
    return {"AssessmentID":r["AssessmentID"],"State":"HELD","Requested":int(r["Requested"]),
            "MaximumMarks":int(r["MaximumMarks"]),"DurationSeconds":r["DurationSeconds"],
            "MinimumTechnicalShortfallStillOpen":int(r["MinimumTechnicalShortfallStillOpen"]),
            "TechnicalCountPlanningOnly":int(r["ScopeAdjustedHistoricalTechnicalCount"]),
            "LineageMembershipsPlanningOnly":len(p["LineagePacketIDs"]),
            "ReasonCodes":sorted(set(reasons)),"Eligible":0,"CapacityCredit":0,"Writes":0,"Activated":False}

@dataclass(frozen=True)
class Blueprint:
    id:str; exam:str; subject:str; mode:str; count:int; marks:int; negative:int; duration:int
    chapters:tuple; concepts:tuple; batch:str=""; coverage:tuple=(); learner:str=""
    route_open:bool=True; mapping_approved:bool=True; revision:int=1; sunday:bool=False
@dataclass(frozen=True)
class Item:
    id:str; lineage:str; version:str; exam:str; subject:str; chapter:str; concept:str; batch:str
    stem:str; options:tuple; keys:tuple; kind:str="ORIGINAL"; pyq_exam:str=""; source_item:str=""
    pyq_exact:bool=False
@dataclass(frozen=True)
class Decision:
    id:str; item_hash:str; blueprint_hash:str; learner:str; expires:int
    rights:bool; teacher:bool; scope:bool; academic:bool; origin:bool
    exact_pyq:bool=False; source_item:str=""; revoked:bool=False
@dataclass(frozen=True)
class Plan:
    blueprint_hash:str; item_hashes:tuple; evidence_hash:str; fingerprint:str
    requested:int; maximum_marks:int; state:str="FUTURE_PUBLICATION_CANDIDATE"; writes:int=0
@dataclass(frozen=True, init=False)
class FixtureEvidence:
    decisions:tuple; now:int; history:tuple
    """Test-only authority object, decisions pinned by exact version + descriptor.
    No production signing/authorization is represented by these values."""
    def __init__(self,decisions,now=10,history=()):
        object.__setattr__(self,"decisions",tuple(decisions));object.__setattr__(self,"now",now);object.__setattr__(self,"history",tuple(tuple(x) for x in history))
    def fingerprint(self):
        return digest({"decisions":[asdict(x) for x in self.decisions],"history":self.history,"now":self.now})
def bp_hash(bp): return digest(asdict(bp))
def item_hash(item): return digest(asdict(item))
def synthetic_id(x): return isinstance(x,str) and x.startswith("SYNTH:") and len(x)>6
def make_plan(bp,items,evidence):
    """Returns (plan or None, all distinct reason codes). No state mutation."""
    reasons=set(); items=tuple(items)
    if not synthetic_id(bp.id):reasons.add("PUBLICATION_NOT_AUTHORIZED")
    if bp.exam not in ("NEET","JEE") or bp.subject not in ("subj_chem","subj_bio","subj_phys","subj_math") or (bp.exam=="JEE" and bp.subject=="subj_bio") or (bp.exam=="NEET" and bp.subject=="subj_math") or not bp.route_open:
        reasons.add("EXAM_ROUTE_HOLD")
    if not bp.mapping_approved:reasons.add("MAPPING_HOLD")
    if not bp.chapters or not bp.concepts:reasons.add("SCOPE_HOLD")
    if bp.mode not in ("CURRICULUM","PYQ","MISTAKE_BASED","MIXED"):
        reasons.add("SCOPE_HOLD")
    if bp.mode=="MIXED" and not bp.coverage:reasons.add("GRAND_COVERAGE_HOLD")
    if bp.mode=="MISTAKE_BASED" and (not synthetic_id(bp.learner) or not evidence.history):reasons.add("PERSONALIZED_MODE_HOLD")
    if bp.mode=="MISTAKE_BASED" and any(len(x)!=3 or x[0]!=bp.learner or x[1] not in bp.concepts or x[2] not in ("MISTAKE","MASTERY_GAP") for x in evidence.history):
        reasons.add("PERSONALIZED_MODE_HOLD")
    if type(bp.count) is not int or bp.count<=0 or bp.marks!=4 or bp.negative!=1 or type(bp.duration) is not int or bp.duration<=0 or len(items)!=bp.count:reasons.add("COUNT_OR_MARKS_MISMATCH")
    if len({i.id for i in items})!=len(items) or len({i.lineage for i in items})!=len(items):reasons.add("DUPLICATE_LINEAGE")
    if len({d.id for d in evidence.decisions})!=len(evidence.decisions):reasons.add("AUTHORITY_MISSING_OR_STALE")
    bh=bp_hash(bp)
    if bp.coverage and not set(bp.coverage)<= {i.chapter for i in items}:reasons.add("GRAND_COVERAGE_HOLD")
    for i in items:
        ih=item_hash(i)
        if not all(synthetic_id(v) for v in (i.id,i.lineage,i.version)):reasons.add("PUBLICATION_NOT_AUTHORIZED")
        if i.exam!=bp.exam or i.subject!=bp.subject:reasons.add("EXAM_ROUTE_HOLD")
        if i.chapter not in bp.chapters or i.concept not in bp.concepts:reasons.add("SCOPE_HOLD")
        if bp.mode=="MISTAKE_BASED" and (bp.learner,i.concept,"MISTAKE") not in evidence.history and (bp.learner,i.concept,"MASTERY_GAP") not in evidence.history:reasons.add("PERSONALIZED_MODE_HOLD")
        if bp.batch and i.batch!=bp.batch:reasons.add("EXACT_BATCH_SCOPE_HOLD")
        normalized=[" ".join(o.split()).casefold() for o in i.options]
        if not i.stem.strip() or len(normalized)!=4 or len(set(normalized))!=4 or not all(normalized) or len(i.keys)!=1 or any(type(k) is not int or not 0<=k<4 for k in i.keys):
            reasons.add("INVALID_OPTIONS_OR_KEY")
        exact=[d for d in evidence.decisions if d.item_hash==ih and d.blueprint_hash==bh and d.learner==bp.learner]
        if len(exact)!=1:reasons.update(("AUTHORITY_MISSING_OR_STALE","VERSION_FINGERPRINT_MISMATCH"))
        else:
            d=exact[0]
            if not synthetic_id(d.id) or d.revoked or d.expires<=evidence.now:reasons.add("AUTHORITY_MISSING_OR_STALE")
            if not d.origin or not d.rights:reasons.add("ORIGIN_RIGHTS_HOLD")
            if not d.teacher:reasons.add("TEACHER_APPROVAL_HOLD")
            if not d.scope:reasons.add("SCOPE_HOLD")
            if not d.academic:reasons.add("ACADEMIC_RELEASE_HOLD")
            if bp.mode=="PYQ" and (not d.exact_pyq or not d.source_item or d.source_item!=i.source_item):
                reasons.add("PYQ_EXACT_AUTHENTICATION_HOLD")
        if bp.mode=="PYQ" and (not i.pyq_exact or i.pyq_exam!=bp.exam or not i.source_item):
            reasons.add("PYQ_EXACT_AUTHENTICATION_HOLD")
    if reasons:return None,tuple(sorted(reasons))
    # Deterministic ordering of synthetic selected versions; never select/pad from a wider pool.
    ihs=tuple(item_hash(i) for i in sorted(items,key=lambda i:(i.lineage,i.id,i.version)))
    eh=evidence.fingerprint()
    fp=digest((bh,ihs,eh,bp.count,bp.count*bp.marks))
    return Plan(bh,ihs,eh,fp,bp.count,bp.count*bp.marks),()

class FixtureStore:
    """Disposable test store with serialized copy-on-commit. No external connections."""
    def __init__(self,reserved=()):
        self.reserved=frozenset(reserved)
        self.lock=threading.RLock()
        self.state={"definitions":{},"links":{},"snapshots":{},"auth":{},"sessions":{},"results":{}}
    def snapshot(self):
        with self.lock:return copy.deepcopy(self.state)
    def fingerprint(self):return digest(self.snapshot())
    def commit(self,bp,items,evidence,plan,inject=""):
        with self.lock:
            if bp.id in self.reserved or not synthetic_id(bp.id):return "DENIED_REAL_TARGET"
            fresh,reason=make_plan(bp,items,evidence)
            if reason or fresh!=plan:return "STALE_OR_INVALID_PLAN"
            # Conflicting partial state across ANY table, even without definition.
            key=bp.id
            if any(key in self.state[t] for t in self.state):
                row=self.state["definitions"].get(key)
                if row=={"plan":plan.fingerprint,"exam":bp.exam,"subject":bp.subject,"sunday":bp.sunday,
                         "count":bp.count,"maximumMarks":bp.count*bp.marks,"duration":bp.duration} and self._coherent(key,plan.fingerprint):
                    return "IDEMPOTENT_NOOP"
                return "CONFLICT_HOLD"
            draft=copy.deepcopy(self.state)
            try:
                draft["definitions"][key]={"plan":plan.fingerprint,"exam":bp.exam,"subject":bp.subject,"sunday":bp.sunday,
                                          "count":bp.count,"maximumMarks":bp.count*bp.marks,"duration":bp.duration}
                for n,h in enumerate(plan.item_hashes):
                    draft["links"].setdefault(key,[]).append(h)
                    if inject=="link" and n==0:raise RuntimeError("synthetic link injection")
                if inject=="snapshot":raise RuntimeError("synthetic snapshot injection")
                payload={"items":list(plan.item_hashes),"plan":plan.fingerprint,"count":bp.count,"maximumMarks":bp.count*bp.marks,"duration":bp.duration,"evidence":plan.evidence_hash,"blueprint":plan.blueprint_hash}
                draft["snapshots"][key]={"payload":payload,"hash":digest(payload)}
                if inject=="auth":raise RuntimeError("synthetic auth injection")
                draft["auth"][key]={"plan":plan.fingerprint,"evidence":plan.evidence_hash,"revoked":False}
                self.state=draft
            except RuntimeError:return "ROLLED_BACK"
            return "SYNTHETIC_COMMITTED"
    def _coherent(self,key,plan_id=None):
        d=self.state["definitions"].get(key);l=self.state["links"].get(key)
        s=self.state["snapshots"].get(key);a=self.state["auth"].get(key)
        if not (d and l and s and a and not a.get("revoked")):return False
        p=s.get("payload",{})
        bound=digest((p.get("blueprint"),tuple(p.get("items",[])),p.get("evidence"),p.get("count"),p.get("maximumMarks")))
        return (bound==p.get("plan") and p.get("evidence")==a.get("evidence") and s.get("hash")==digest(p) and d.get("plan")==p.get("plan")==a.get("plan") and
                (plan_id is None or plan_id==d["plan"]) and l==p.get("items") and
                len(l)==len(set(l))==d.get("count")==p.get("count") and
                d.get("maximumMarks")==p.get("maximumMarks") and d.get("duration")==p.get("duration"))
    def access(self,key,exam,learner,operation="start",sunday=False):
        with self.lock:
            if key in self.reserved or not synthetic_id(key):return "DENIED_HELD_OR_UNKNOWN"
            if operation not in ("start","list","deep_link","generic_create","resume"):return "DENIED_UNKNOWN_OPERATION"
            if operation=="generic_create":return "DENIED_RESERVED_CREATION"
            d=self.state["definitions"].get(key)
            if not d or d.get("exam")!=exam:return "DENIED_EXAM_OR_UNKNOWN"
            if d.get("sunday",False)!=sunday:return "DENIED_CHANNEL"
            if d.get("private"):
                return "SYNTHETIC_OWNER_ACCESS" if d.get("owner")==learner else "DENIED_LEARNER"
            if not self._coherent(key):return "DENIED_COHERENCE_OR_REVOCATION"
            if operation=="resume":
                s=self.state["sessions"].get(key)
                if not s or s.get("learner")!=learner or s.get("snapshot")!=self.state["snapshots"][key]["hash"]:return "DENIED_SESSION"
                return "SYNTHETIC_RESUME_UNCHANGED"
            return "SYNTHETIC_ACCESS_ALLOWED"

def release_gate(*_args,**_kwargs):
    # Explicit hard boundary under ER4 authorization, including receipts or synthetic decisions.
    return "DENIED_REAL_RELEASE"
