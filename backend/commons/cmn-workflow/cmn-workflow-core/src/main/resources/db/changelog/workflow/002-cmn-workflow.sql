--liquibase formatted sql logicalFilePath:cmn-workflow/002-cmn-workflow

--changeset wyhzz:cmn-wf-binding
CREATE TABLE cmn_workflow_binding (
    id            bigint       PRIMARY KEY,
    tenant_id     varchar(40)  NOT NULL,
    business_type varchar(64)  NOT NULL,
    flow_code     varchar(40)  NOT NULL,
    created_by    varchar(64)  NOT NULL,
    created_at    timestamptz  NOT NULL DEFAULT now(),
    updated_by    varchar(64),
    updated_at    timestamptz,
    CONSTRAINT uk_cmn_wf_binding UNIQUE (tenant_id, business_type)
);
CREATE INDEX idx_cmn_wf_binding_flow
    ON cmn_workflow_binding (tenant_id, flow_code);
--rollback DROP TABLE cmn_workflow_binding;

--changeset wyhzz:cmn-wf-instance
CREATE TABLE cmn_workflow_instance (
    id                 bigint       PRIMARY KEY,
    tenant_id          varchar(40)  NOT NULL,
    business_type      varchar(64)  NOT NULL,
    business_id        varchar(40)  NOT NULL,
    engine_instance_id bigint,
    title              varchar(200) NOT NULL,
    initiator_id       varchar(64)  NOT NULL,
    status             varchar(20)  NOT NULL,
    created_at         timestamptz  NOT NULL DEFAULT now(),
    updated_at         timestamptz,
    CONSTRAINT ck_cmn_wf_status CHECK
        (status IN ('RUNNING','REJECTED','REVOKED','APPROVED','TERMINATED'))
);
CREATE UNIQUE INDEX uk_cmn_wf_active
    ON cmn_workflow_instance (tenant_id, business_type, business_id)
    WHERE status IN ('RUNNING','REJECTED','REVOKED');
CREATE UNIQUE INDEX uk_cmn_wf_engine
    ON cmn_workflow_instance (tenant_id, engine_instance_id);
--rollback DROP TABLE cmn_workflow_instance;

--changeset wyhzz:cmn-wf-audit
CREATE TABLE cmn_workflow_audit (
    id          bigint       PRIMARY KEY,
    tenant_id   varchar(40)  NOT NULL,
    action      varchar(32)  NOT NULL,
    target      varchar(128) NOT NULL,
    content     text,
    operator_id varchar(64)  NOT NULL,
    created_at  timestamptz  NOT NULL DEFAULT now()
);
--rollback DROP TABLE cmn_workflow_audit;
