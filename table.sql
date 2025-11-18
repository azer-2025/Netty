CREATE TABLE user (
                      id BIGINT AUTO_INCREMENT PRIMARY KEY,
                      username VARCHAR(50) UNIQUE NOT NULL,
                      create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE message (
                         id BIGINT AUTO_INCREMENT PRIMARY KEY,
                         sender VARCHAR(50),
                         content TEXT,
                         type VARCHAR(10),  -- CHAT / JOIN / LEAVE
                         create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
Create table sender (
  id bigint auto_increment primary key,
  sender varchar(50),
  username varchar(50),
  content text,
  create_time timestamp default current_timestamp
);
