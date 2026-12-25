"""Synthetic parser validation only; never runs Android or Gradle."""
import argparse, importlib.util, pathlib, tempfile, xml.etree.ElementTree as ET
from pathlib import Path
parser=argparse.ArgumentParser()
parser.add_argument("--source",type=Path,required=True,help="exact tracked candidate, read only")
a=parser.parse_args()
spec=importlib.util.spec_from_file_location("er2",Path(__file__).with_name("ER2.py"))
m=importlib.util.module_from_spec(spec);spec.loader.exec_module(m)
source=a.source.resolve();inv=m.inventory()
assert m.verify_tracked(source,inv)==473
with tempfile.TemporaryDirectory(prefix="ER2-synthetic-only-") as tmp:
    d=Path(tmp);traced=m.make_clones(source,d,inv)
    assert m.verify_tracked(d/"Baseline",inv,True)==473
    assert m.verify_tracked(d/"Traced",traced,True)==474
    assert len(set(inv)^set(traced))==1
    assert sum(inv[r]!=traced[r] for r in inv)==1
    for name,trace in (("b",False),("t",True)):
        folder=d/name;folder.mkdir()
        tests=dict(m.HIST)
        if trace:tests[m.P]=m.PROBE
        for cl,test in tests.items():
            root=ET.Element("testsuite");tc=ET.SubElement(root,"testcase",classname=cl,name=test)
            if cl in m.HIST:
                msg="Must contain 18 pre-configured Chemistry assessments expected:<18> but was:<0>" if cl==m.F1 else "Biology assessments must be present"
                ET.SubElement(tc,"failure",message=msg,type="java.lang.AssertionError")
            if trace:
                lines=["INIT_PUBLISHED_COUNT|0","PHYSICS_DONE|"+m.PHYS,"GUARD_ROWS|"+m.PHYS,"GUARD_RETURN","INIT_COMPLETE"]
                if cl==m.P:
                    lines+=["TARGET|%s|%d|%d|false|false"%(i,*v) for i,v in sorted(m.expected_targets().items())]+["PROBE_COMPLETE|31"]
                ET.SubElement(root,"system-out").text="\n".join(m.PREFIX+x for x in lines)
            ET.ElementTree(root).write(folder/("TEST-"+cl+".xml"),encoding="utf-8")
        out=m.parse_phase(folder,trace,1)
        assert len(out["Cases"])==len(tests)
        if trace: assert len(out["Traces"][m.P]["TargetRows"])==31
    tdir=d/"t";f=tdir/("TEST-"+m.P+".xml");original=f.read_bytes()
    def reject(label,mut=None,code=1):
        if mut:f.write_bytes(mut(original))
        try:m.parse_phase(tdir,True,code)
        except ValueError:print("SYNTHETIC REJECT",label)
        else:raise AssertionError(label)
        finally:f.write_bytes(original)
    reject("unexpected Gradle exit",code=0)
    reject("fallthrough marker",lambda x:x.replace(b"GUARD_RETURN",b"GUARD_FALLTHROUGH"))
    reject("nonempty initial DB",lambda x:x.replace(b"INIT_PUBLISHED_COUNT|0",b"INIT_PUBLISHED_COUNT|1"))
    reject("missing Physics exact ID",lambda x:x.replace(m.PHYS.encode(),b"other:subj_phys:NEET"))
    reject("published target",lambda x:x.replace(b"false|false",b"true|true",1))
    reject("unreported target",lambda x:x.replace(b"PREPVIA_ER2|TARGET|",b"IGNORED|TARGET|",1))
    reject("wrong test identity",lambda x:x.replace(m.PROBE.encode(),b"otherTest",1))
    reject("diagnostic failure",lambda x:x.replace(b" />",b'><failure type="java.lang.Error" /></testcase>',1))
assert m.verify_tracked(source,inv)==473
print("PASS: 473 tracked pre/post, clone inventories, two positive synthetic phases and eight rejected synthetic violations. No actual Android test executed.")
