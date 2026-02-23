CREATE TABLE users (
                       id BIGINT PRIMARY KEY AUTO_INCREMENT,
                       email VARCHAR(255) NOT NULL UNIQUE,
                       password_hash VARCHAR(255) NOT NULL,
                       role VARCHAR(50) NOT NULL,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE jobs (
                      id BIGINT PRIMARY KEY AUTO_INCREMENT,
                      name VARCHAR(255) NOT NULL,
                      handler_key VARCHAR(100) NOT NULL,
                      payload JSON,
                      enabled BOOLEAN DEFAULT TRUE,
                      created_by BIGINT,
                      created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE job_runs (
                          id BIGINT PRIMARY KEY AUTO_INCREMENT,
                          job_id BIGINT NOT NULL,
                          status VARCHAR(50) NOT NULL,
                          attempt INT NOT NULL,
                          idempotency_key VARCHAR(255),
                          started_at TIMESTAMP NULL,
                          finished_at TIMESTAMP NULL,
                          next_run_at TIMESTAMP NULL
);
