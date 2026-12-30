CREATE DATABASE sparkhub;
GO
USE sparkhub;
GO
CREATE TABLE [role] (
  id BIGINT NOT NULL IDENTITY(1,1),
  name NVARCHAR(50) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_role_name UNIQUE (name)
);
CREATE TABLE [user] (
  id BIGINT NOT NULL IDENTITY(1,1),
  username NVARCHAR(100) NOT NULL,
  password NVARCHAR(255) NOT NULL,
  email NVARCHAR(100) DEFAULT NULL,
  avatar NVARCHAR(255) DEFAULT NULL,
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT uk_user_username UNIQUE (username)
);
CREATE UNIQUE INDEX uk_user_email ON [user](email) WHERE email IS NOT NULL;
CREATE TABLE [user_role] (
  id BIGINT NOT NULL IDENTITY(1,1),
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_user_role UNIQUE (user_id, role_id),
  CONSTRAINT fk_userrole_user FOREIGN KEY (user_id) REFERENCES [user] (id),
  CONSTRAINT fk_userrole_role FOREIGN KEY (role_id) REFERENCES role (id)
);
CREATE TABLE [category] (
  id BIGINT NOT NULL IDENTITY(1,1),
  name NVARCHAR(100) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT uk_category_name UNIQUE (name)
);
CREATE TABLE [project] (
  id BIGINT NOT NULL IDENTITY(1,1),
  creator_id BIGINT NOT NULL,
  category_id BIGINT NOT NULL,
  title NVARCHAR(255) NOT NULL,
  description NVARCHAR(MAX),
  cover_image NVARCHAR(255) DEFAULT NULL,
  goal_amount DECIMAL(18,2) NOT NULL,
  current_amount DECIMAL(18,2) NOT NULL DEFAULT '0.00',
  end_time DATETIME2 NOT NULL,
  status INT NOT NULL DEFAULT '0',
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT fk_project_user FOREIGN KEY (creator_id) REFERENCES [user] (id),
  CONSTRAINT fk_project_category FOREIGN KEY (category_id) REFERENCES category (id)
);
CREATE TABLE [project_reward] (
  id BIGINT NOT NULL IDENTITY(1,1),
  project_id BIGINT NOT NULL,
  title NVARCHAR(255) NOT NULL,
  description NVARCHAR(MAX),
  amount DECIMAL(18,2) NOT NULL,
  stock INT DEFAULT NULL CHECK (stock >= 0),
  image_url NVARCHAR(255) DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_reward_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE
);
CREATE TABLE [backing] (
  id BIGINT NOT NULL IDENTITY(1,1),
  backer_id BIGINT NOT NULL,
  project_id BIGINT NOT NULL,
  reward_id BIGINT NOT NULL,
  backing_amount DECIMAL(18,2) NOT NULL,
  status INT NOT NULL DEFAULT '0',
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT fk_backing_user FOREIGN KEY (backer_id) REFERENCES [user] (id),
  CONSTRAINT fk_backing_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE,
  CONSTRAINT fk_backing_reward FOREIGN KEY (reward_id) REFERENCES project_reward (id)
);
CREATE TABLE [user_favorite] (
  id BIGINT NOT NULL IDENTITY(1,1),
  user_id BIGINT NOT NULL,
  project_id BIGINT NOT NULL,
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT uk_user_project UNIQUE (user_id, project_id),
  CONSTRAINT fk_favorite_user FOREIGN KEY (user_id) REFERENCES [user] (id),
  CONSTRAINT fk_favorite_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE
);
CREATE TABLE [project_comment] (
  id BIGINT NOT NULL IDENTITY(1,1),
  project_id BIGINT NOT NULL,
  user_id BIGINT NOT NULL,
  parent_id BIGINT DEFAULT NULL,
  content NVARCHAR(MAX) NOT NULL,
  like_count INT NOT NULL DEFAULT '0',
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT fk_comment_project FOREIGN KEY (project_id) REFERENCES project (id) ON DELETE CASCADE,
  CONSTRAINT fk_comment_user FOREIGN KEY (user_id) REFERENCES [user] (id),
  CONSTRAINT fk_comment_parent FOREIGN KEY (parent_id) REFERENCES project_comment (id)
);
CREATE TABLE [project_comment_like] (
  id BIGINT NOT NULL IDENTITY(1,1),
  user_id BIGINT NOT NULL,
  comment_id BIGINT NOT NULL,
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  PRIMARY KEY (id),
  CONSTRAINT uk_user_comment UNIQUE (user_id, comment_id),
  CONSTRAINT fk_like_user FOREIGN KEY (user_id) REFERENCES [user] (id),
  CONSTRAINT fk_like_comment FOREIGN KEY (comment_id) REFERENCES project_comment (id) ON DELETE CASCADE
);
CREATE TABLE [notification] (
  id BIGINT NOT NULL IDENTITY(1,1),
  recipient_id BIGINT NOT NULL,
  type NVARCHAR(50) NOT NULL,
  content NVARCHAR(MAX) NOT NULL,
  link_url NVARCHAR(255) DEFAULT NULL,
  is_read BIT NOT NULL DEFAULT '0',
  create_time DATETIME2 NOT NULL DEFAULT SYSDATETIME(),
  sender_id BIGINT DEFAULT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_notification_recipient FOREIGN KEY (recipient_id) REFERENCES [user] (id),
  CONSTRAINT fk_notification_sender FOREIGN KEY (sender_id) REFERENCES [user] (id)
);
