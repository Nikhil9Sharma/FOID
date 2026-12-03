USE foid;
drop table member_profile;

CREATE TABLE member_profiles (
    profile_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    date_of_birth DATE,
    phone VARCHAR(25),
    address VARCHAR(500),
    state VARCHAR(100),
    postal_code VARCHAR(20),
    country VARCHAR(100),
    profile_image_url VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    CONSTRAINT fk_profile_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE
);
CREATE TABLE users (
	user_id BIGINT,
    email VARCHAR(225),
    password_Hash VARCHAR(225),
    role VARCHAR(225),
    account_status VARCHAR(225),
    email_verified BOOLEAN,
    created_at TIMESTAMP,
    updated_at TIMESTAMP
);
CREATE TABLE EVENTS(
EVENT_ID BIGINT NOT NULL PRIMARY KEY,
TITLE VARCHAR(255) NOT NULL,
DESCRIPTION TEXT,
START_AT DATETIME NOT NULL,
END_AT DATETIME,
LOCATION VARCHAR(255),
EVENT_TYPE VARCHAR(50),
STATUS VARCHAR(50) NOT NULL DEFAULT "UPCOMING",
REGISTRATION_URL VARCHAR(500),
CREATED_BY BIGINT,
CREATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
UPDATED_AT TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, 
CONSTRAINT fk_event_creator 
	FOREIGN KEY (created_by) REFERENCES users(user_id) ON DELETE SET NULL,
INDEX idx_event_start(start_at),
INDEX idx_event_status(status)
);

CREATE TABLE event_media (
    media_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    media_url VARCHAR(1000) NOT NULL,
    media_type VARCHAR(30) NOT NULL,
    caption VARCHAR(255),
    display_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_media_event
        FOREIGN KEY (event_id)
        REFERENCES events(event_id)
        ON DELETE CASCADE
);

CREATE TABLE event_registrations (
    registration_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    event_id BIGINT NOT NULL,
    registration_status VARCHAR(30)
        NOT NULL DEFAULT 'REGISTERED',
    registered_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_registration_user
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
        ON DELETE CASCADE,

    CONSTRAINT fk_registration_event
        FOREIGN KEY (event_id)
        REFERENCES events(event_id)
        ON DELETE CASCADE,

    CONSTRAINT uq_user_event
        UNIQUE (user_id, event_id),

    INDEX idx_registration_event (event_id)
);

CREATE TABLE education_resources (
    resource_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    category VARCHAR(100),
    resource_url VARCHAR(1000),
    country VARCHAR(100),
    status VARCHAR(30) DEFAULT 'PUBLISHED',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
        ON UPDATE CURRENT_TIMESTAMP,

    INDEX idx_resource_category (category),
    INDEX idx_resource_status (status)
);

CREATE TABLE team_members (
    team_member_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    full_name VARCHAR(200) NOT NULL,
    position VARCHAR(150),
    biography TEXT,
    image_url VARCHAR(500),
    display_order INT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE team_social_links (
    social_link_id BIGINT PRIMARY KEY AUTO_INCREMENT,
    team_member_id BIGINT NOT NULL,
    platform VARCHAR(50) NOT NULL,
    profile_url VARCHAR(500) NOT NULL,

    CONSTRAINT fk_social_team
        FOREIGN KEY (team_member_id)
        REFERENCES team_members(team_member_id)
        ON DELETE CASCADE
);
