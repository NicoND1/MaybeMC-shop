CREATE TABLE beta_access
(
    id           int PRIMARY KEY NOT NULL AUTO_INCREMENT,
    token        varchar(6)      NOT NULl,
    cause        varchar(255)    NOT NULL,
    issuer       varchar(36)     NOT NULL,
    claimer      varchar(36) NULL,
    time_created TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expiry       TIMESTAMP       NOT NULL
);

CREATE INDEX beta_access_claimer_idx ON beta_access (claimer);
CREATE UNIQUE INDEX beta_access_token_idx ON beta_access (token);
