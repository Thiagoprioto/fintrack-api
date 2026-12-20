CREATE TABLE tb_auth (
    user_id  BIGINT NOT NULL,
    email    VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    CONSTRAINT pk_auth PRIMARY KEY (user_id),
    CONSTRAINT uk_auth_email UNIQUE (email),
    CONSTRAINT fk_auth_user FOREIGN KEY (user_id) REFERENCES tb_user (id) ON DELETE CASCADE
);

INSERT INTO tb_auth (user_id, email, password)
SELECT id, email, password
FROM tb_user;

ALTER TABLE tb_user
    DROP CONSTRAINT uk_user_email,
    DROP COLUMN email,
    DROP COLUMN password;
