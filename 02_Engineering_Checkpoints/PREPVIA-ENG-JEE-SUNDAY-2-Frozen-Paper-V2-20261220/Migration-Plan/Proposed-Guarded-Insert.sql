-- Design query only: execute inside the same Room transaction that creates the unpublished
-- definition, validates governed revision bindings, verifies frozen bytes, and sets up dispatch.
-- Affected row count MUST be exactly one; otherwise rollback. No REPLACE.
INSERT INTO ace_jee_paper_snapshots_v2
    (assessmentId,slotId,formatVersion,createdAt,sha256,canonicalPayload)
SELECT :assessmentId,:slotId,:formatVersion,:createdAt,:sha256,:canonicalPayload
FROM assessment_definitions d
WHERE d.id=:assessmentId AND d.examType=:examType
AND d.examType IN ('JEE_MAIN','JEE_ADVANCED') AND d.isPublished=0
AND d.startTime=:opensAt AND d.endTime=:closesAt AND d.resultReleaseTime=:resultsAt
AND d.durationSeconds=10800 AND d.questionCount=:questionCount AND d.maximumMarks=:maximumMarks
AND :createdAt>=0 AND :createdAt<d.startTime AND :formatVersion=2
AND NOT EXISTS (SELECT 1 FROM assessment_sessions s WHERE s.assessmentId=d.id)
AND NOT EXISTS (SELECT 1 FROM ace_assessment_snapshots v1 WHERE v1.assessmentId=d.id)
AND NOT EXISTS (SELECT 1 FROM ace_jee_paper_snapshots_v2 v2 WHERE v2.assessmentId=d.id OR v2.slotId=:slotId);
