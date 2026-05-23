CREATE TABLE IF NOT EXISTS users (
    id UUID PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    department VARCHAR(80),
    active BOOLEAN NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS reimbursement_requests (
    id UUID PRIMARY KEY,
    requester_id UUID NOT NULL REFERENCES users(id),
    title VARCHAR(140) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    amount NUMERIC(12, 2) NOT NULL,
    category VARCHAR(40) NOT NULL,
    status VARCHAR(40) NOT NULL,
    expense_date DATE NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS receipts (
    id UUID PRIMARY KEY,
    reimbursement_request_id UUID NOT NULL REFERENCES reimbursement_requests(id) ON DELETE CASCADE,
    file_name VARCHAR(255) NOT NULL,
    file_type VARCHAR(120) NOT NULL,
    file_url VARCHAR(800) NOT NULL,
    uploaded_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS approval_history (
    id UUID PRIMARY KEY,
    reimbursement_request_id UUID NOT NULL REFERENCES reimbursement_requests(id) ON DELETE CASCADE,
    actor_id UUID NOT NULL REFERENCES users(id),
    action VARCHAR(40) NOT NULL,
    previous_status VARCHAR(40),
    new_status VARCHAR(40),
    comment VARCHAR(2000),
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS payment_orders (
    id UUID PRIMARY KEY,
    reimbursement_request_id UUID NOT NULL UNIQUE REFERENCES reimbursement_requests(id),
    amount NUMERIC(12, 2) NOT NULL,
    payment_method VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL,
    paid_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_reimbursement_requester ON reimbursement_requests(requester_id);
CREATE INDEX IF NOT EXISTS idx_reimbursement_status ON reimbursement_requests(status);
CREATE INDEX IF NOT EXISTS idx_reimbursement_category ON reimbursement_requests(category);
CREATE INDEX IF NOT EXISTS idx_receipts_request ON receipts(reimbursement_request_id);
CREATE INDEX IF NOT EXISTS idx_history_request ON approval_history(reimbursement_request_id);
CREATE INDEX IF NOT EXISTS idx_payment_status ON payment_orders(status);
