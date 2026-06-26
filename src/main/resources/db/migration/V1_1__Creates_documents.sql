CREATE TABLE IF NOT EXISTS documents
(
    id          BIGSERIAL PRIMARY KEY,
    file_name    VARCHAR(255),
    code        VARCHAR(100),
    title       VARCHAR(255),
    description VARCHAR(255),
    category    VARCHAR(255),
    status      VARCHAR(50),
    created_at  TIMESTAMP WITHOUT TIME ZONE,
    created_by  BIGINT
);
