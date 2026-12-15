-- V2: una skill no puede repetirse dentro del mismo proyecto.
-- No se edita V1 (ya aplicada): este cambio va en una migración nueva.

-- 1) Si ya existen skills repetidas, los usuarios pasan a la skill más antigua (menor id)
UPDATE users u
SET id_skill = k.keep_id
FROM (
    SELECT s.id AS dup_id,
           (SELECT MIN(s2.id)
              FROM skills s2
             WHERE s2.id_project = s.id_project
               AND s2.description = s.description) AS keep_id
    FROM skills s
) k
WHERE u.id_skill = k.dup_id
  AND k.keep_id <> k.dup_id;

-- 2) Se borran las skills repetidas (queda la de menor id)
DELETE FROM skills s
WHERE s.id > (SELECT MIN(s2.id)
                FROM skills s2
               WHERE s2.id_project = s.id_project
                 AND s2.description = s.description);

-- 3) Se impide que vuelvan a repetirse
ALTER TABLE skills
    ADD CONSTRAINT uq_skills_project_description UNIQUE (id_project, description);
