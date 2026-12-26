CREATE TABLE transactions (
    id          BIGINT GENERATED ALWAYS AS IDENTITY,
    description VARCHAR(255)   NOT NULL,
    amount      NUMERIC(12, 2) NOT NULL,
    type        VARCHAR(20)    NOT NULL,
    category    VARCHAR(30)    NOT NULL,
    date        DATE           NOT NULL,
    created_at  TIMESTAMPTZ    NOT NULL DEFAULT now(),

    CONSTRAINT pk_transactions PRIMARY KEY (id),
    CONSTRAINT ck_transactions_amount_positive CHECK (amount > 0),
    CONSTRAINT ck_transactions_type CHECK (type IN ('ENTRADA', 'SAIDA'))
);

-- Usado nos filtros por período
CREATE INDEX idx_transactions_date ON transactions (date);
