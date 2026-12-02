CREATE EXTENSION IF NOT EXISTS "pgcrypto";
-- 1. Tabela de Usuários
CREATE TABLE IF NOT EXISTS users
(
    id            UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    username      VARCHAR(50)  NOT NULL UNIQUE,
    email         VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    is_active     BOOLEAN                  DEFAULT TRUE,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 2. Tabela de Projetos
CREATE TABLE IF NOT EXISTS projects
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    name        VARCHAR(100) NOT NULL,
    owner_id    UUID         NOT NULL REFERENCES users (id),
    archived_at TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 3. Membros do Projeto
CREATE TABLE IF NOT EXISTS project_members
(
    project_id UUID REFERENCES projects (id) ON DELETE CASCADE,
    user_id    UUID REFERENCES users (id) ON DELETE CASCADE,
    role       VARCHAR(20)              DEFAULT 'MEMBER', -- RF05: ADMIN, MEMBER, VIEWER
    joined_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id)
);

-- 4. Tabela de Quadros
CREATE TABLE IF NOT EXISTS boards
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    project_id  UUID REFERENCES projects (id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    color_hex   VARCHAR(7)               DEFAULT '#ebecf0',
    is_archived BOOLEAN                  DEFAULT FALSE, -- RF10: Arquivamento
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 5. Grupos de Tarefas
CREATE TABLE IF NOT EXISTS task_groups
(
    id          UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    board_id    UUID REFERENCES boards (id) ON DELETE CASCADE,
    name        VARCHAR(100) NOT NULL,
    position    INTEGER      NOT NULL, -- RF12: Ordenação dinâmica
    is_archived BOOLEAN                  DEFAULT FALSE,
    created_at  TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 6. Tarefas
CREATE TABLE IF NOT EXISTS tasks
(
    id            UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    project_id    UUID REFERENCES projects (id) ON DELETE CASCADE,
    task_group_id UUID REFERENCES task_groups (id) ON DELETE CASCADE,
    creator_id    UUID REFERENCES users (id),
    assignee_id   UUID         REFERENCES users (id) ON DELETE SET NULL,
    assignee_email VARCHAR(100),
    title         VARCHAR(200) NOT NULL,
    description   TEXT,
    status        VARCHAR(100),
    priority      VARCHAR(20) CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH')),
    position      INTEGER      NOT NULL, -- RF15: Reordenamento
    due_date      TIMESTAMP WITH TIME ZONE,
    is_archived   BOOLEAN                  DEFAULT FALSE,
    created_at    TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- 7. Subtarefas
CREATE TABLE IF NOT EXISTS subtasks
(
    id           UUID PRIMARY KEY         DEFAULT gen_random_uuid(),
    task_id      UUID REFERENCES tasks (id) ON DELETE CASCADE,
    description  TEXT    NOT NULL,
    is_completed BOOLEAN                  DEFAULT FALSE,
    position     INTEGER NOT NULL,
    created_at   TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP
);

-- A task can be assigned to multiple registered users.
CREATE TABLE IF NOT EXISTS task_assignees
(
    task_id     UUID NOT NULL REFERENCES tasks (id) ON DELETE CASCADE,
    user_id     UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    position    INTEGER NOT NULL DEFAULT 0,
    assigned_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (task_id, user_id)
);

-- Migrações (idempotentes: rodam a cada inicialização sem efeito se já aplicadas)

-- Marca o que foi arquivado em cascata pelo arquivamento do projeto, para que
-- restaurar o projeto não desarquive o que já estava arquivado antes.
ALTER TABLE boards      ADD COLUMN IF NOT EXISTS archived_with_project BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE task_groups ADD COLUMN IF NOT EXISTS archived_with_project BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS archived_with_project BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS project_id UUID REFERENCES projects (id) ON DELETE CASCADE;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS task_group_id UUID REFERENCES task_groups (id) ON DELETE CASCADE;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS creator_id UUID REFERENCES users (id);
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS assignee_id UUID REFERENCES users (id) ON DELETE SET NULL;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS assignee_email VARCHAR(100);
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS tag VARCHAR(50);
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS status VARCHAR(100);
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS description TEXT;
ALTER TABLE tasks       ADD COLUMN IF NOT EXISTS completed_at TIMESTAMP WITH TIME ZONE;

-- Replace legacy uuid-ossp defaults on existing databases. PostgreSQL provides
-- gen_random_uuid() natively, so inserts do not need to load uuid-ossp.
ALTER TABLE users       ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE projects   ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE boards     ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE task_groups ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE tasks      ALTER COLUMN id SET DEFAULT gen_random_uuid();
ALTER TABLE subtasks   ALTER COLUMN id SET DEFAULT gen_random_uuid();

INSERT INTO boards (name, project_id)
SELECT 'Quadro principal', p.id
FROM projects p
WHERE NOT EXISTS (
    SELECT 1 FROM boards b WHERE b.project_id = p.id
);

INSERT INTO task_groups (name, position, board_id)
SELECT defaults.name, defaults.position, b.id
FROM boards b
CROSS JOIN (VALUES ('A Fazer', 0), ('Em Andamento', 1), ('Concluída', 2))
    AS defaults(name, position)
WHERE b.name = 'Quadro principal'
  AND NOT EXISTS (
      SELECT 1 FROM task_groups tg WHERE tg.board_id = b.id
  );

-- Migrate tasks from the legacy project/status columns to their task-group relation.
UPDATE tasks t
SET task_group_id = (
    SELECT tg.id
    FROM task_groups tg
    JOIN boards b ON b.id = tg.board_id
    WHERE b.project_id = t.project_id
      AND tg.is_archived = FALSE
      AND b.is_archived = FALSE
    ORDER BY
        CASE WHEN t.status IS NOT NULL AND lower(tg.name) = lower(t.status) THEN 0 ELSE 1 END,
        tg.position
    LIMIT 1
)
WHERE t.task_group_id IS NULL;

UPDATE tasks t
SET project_id = b.project_id
FROM task_groups tg
JOIN boards b ON b.id = tg.board_id
WHERE t.task_group_id = tg.id
  AND t.project_id IS DISTINCT FROM b.project_id;

UPDATE tasks t
SET status = tg.name
FROM task_groups tg
WHERE t.task_group_id = tg.id
  AND t.status IS DISTINCT FROM tg.name;

UPDATE tasks t
SET assignee_id = u.id
FROM users u
WHERE t.assignee_id IS NULL
  AND t.assignee_email IS NOT NULL
  AND lower(trim(u.email)) = lower(trim(t.assignee_email));

UPDATE tasks t
SET assignee_email = u.email
FROM users u
WHERE t.assignee_id = u.id
  AND t.assignee_email IS DISTINCT FROM u.email;

INSERT INTO task_assignees (task_id, user_id, position)
SELECT id, assignee_id, 0
FROM tasks
WHERE assignee_id IS NOT NULL
ON CONFLICT (task_id, user_id) DO NOTHING;
