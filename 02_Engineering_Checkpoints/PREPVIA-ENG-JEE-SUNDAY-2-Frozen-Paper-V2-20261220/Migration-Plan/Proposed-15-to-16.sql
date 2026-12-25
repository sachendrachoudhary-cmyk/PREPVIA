-- Design candidate only; do NOT run on existing app DB.
-- No change to V1 snapshot tables or their digest/revision.
CREATE TABLE IF NOT EXISTS ace_jee_paper_snapshots_v2 (
    assessmentId TEXT NOT NULL PRIMARY KEY,
    slotId TEXT NOT NULL,
    formatVersion INTEGER NOT NULL,
    createdAt INTEGER NOT NULL,
    sha256 TEXT NOT NULL,
    canonicalPayload BLOB NOT NULL,
    FOREIGN KEY (assessmentId) REFERENCES assessment_definitions(id)
        ON UPDATE NO ACTION ON DELETE RESTRICT
);
CREATE UNIQUE INDEX IF NOT EXISTS index_ace_jee_paper_snapshots_v2_slotId
    ON ace_jee_paper_snapshots_v2(slotId);
