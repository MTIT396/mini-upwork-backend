
CREATE TABLE client_profiles (
    user_id       BIGINT       NOT NULL,
    company_name  VARCHAR(150),
    description   TEXT,
    country_code  CHAR(2),
    created_at    TIMESTAMP    NOT NULL DEFAULT now(),
    updated_at    TIMESTAMP    NOT NULL DEFAULT now(),
    CONSTRAINT pk_client_profiles PRIMARY KEY (user_id),
    CONSTRAINT fk_client_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE freelancer_profiles (
    user_id           BIGINT         NOT NULL,
    headline          VARCHAR(200),
    bio               TEXT,
    hourly_rate       DECIMAL(12,2),
    currency_code     CHAR(3),
    experience_years  INT,
    portfolio_url     VARCHAR(500),
    created_at        TIMESTAMP      NOT NULL DEFAULT now(),
    updated_at        TIMESTAMP      NOT NULL DEFAULT now(),
    CONSTRAINT pk_freelancer_profiles PRIMARY KEY (user_id),
    CONSTRAINT fk_freelancer_profiles_user
        FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_freelancer_hourly_rate
        CHECK (hourly_rate IS NULL OR hourly_rate >= 0),
    CONSTRAINT chk_freelancer_experience_years
        CHECK (experience_years IS NULL OR experience_years >= 0)
);
