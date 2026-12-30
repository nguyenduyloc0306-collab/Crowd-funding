USE sparkhub;
GO
SET IDENTITY_INSERT [role] ON;
INSERT INTO [role] (id, name) VALUES
(1, N'ROLE_USER'),
(2, N'ROLE_CREATOR'),
(3, N'ROLE_ADMIN');
SET IDENTITY_INSERT [role] OFF;
SET IDENTITY_INSERT [category] ON;
INSERT INTO [category] (id, name) VALUES
(1, N'科技'),
(2, N'设计'),
(3, N'游戏'),
(4, N'影视'),
(5, N'音乐');
SET IDENTITY_INSERT [category] OFF;
SET IDENTITY_INSERT [user] ON;
INSERT INTO [user] (id, username, password, email, avatar, create_time) VALUES
(101, N'admin', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'admin@sparkhub.com', N'/uploads/avatar6.jpg', SYSDATETIME()),
(102, N'alice', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'alice@example.com', N'/uploads/avatar1.jpg', SYSDATETIME()),
(103, N'bob', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'bob@example.com', N'/uploads/avatar2.jpg', SYSDATETIME()),
(104, N'charlie', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'charlie@example.com', N'/uploads/avatar3.jpg', SYSDATETIME()),
(105, N'dave', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'dave@example.com', N'/uploads/avatar4.jpg', SYSDATETIME()),
(106, N'eve', N'$2a$10$vBiupb2crCt4vibEpaAm9OQ8NuE9INaof9S/tUkL7zTlVCfKzJghe', N'eve@example.com', N'/uploads/avatar5.jpg', SYSDATETIME());
SET IDENTITY_INSERT [user] OFF;
INSERT INTO [user_role] (user_id, role_id) VALUES
(101, 1), (101, 2), (101, 3),
(102, 1), (102, 2),
(103, 1), (103, 2),
(104, 1),
(105, 1),
(106, 1), (106, 2);
SET IDENTITY_INSERT [project] ON;
INSERT INTO [project] (id, creator_id, category_id, title, description, cover_image, goal_amount, current_amount, end_time, status, create_time) VALUES
(10, 102, 1, N'E-Ink 电子墨水屏智能日历', N'一款可以自动同步日程的极简桌面日历，采用 E-Ink 屏幕，超长待机。', N'/uploads/project_10_cover.jpg', 50000.00, 398.00, DATEADD(DAY, 30, SYSDATETIME()), 1, SYSDATETIME()),
(11, 103, 3, N'《像素神域》- 复古风Roguelike RPG', N'重拾童年记忆！一款融合了经典 RPG 元素与 Roguelike 随机性的独立游戏。', N'/uploads/project_11_cover.jpg', 100000.00, 102650.00, DATEADD(DAY, -10, SYSDATETIME()), 2, DATEADD(DAY, -40, SYSDATETIME())),
(12, 102, 2, N'模块化磁吸桌面收纳系统', N'自由组合，无限扩展。让你的桌面告别凌乱，所有配件均采用磁吸设计。', N'/uploads/project_12_cover.jpg', 80000.00, 600.00, DATEADD(DAY, -5, SYSDATETIME()), 3, DATEADD(DAY, -35, SYSDATETIME())),
(13, 106, 5, N'《城市边缘》- 我的第一张独立民谣专辑', N'记录我在城市中行走的故事，10首原创歌曲，希望能通过众筹完成录音和制作。', N'/uploads/project_13_cover.jpg', 30000.00, 0.00, DATEADD(DAY, 45, SYSDATETIME()), 0, SYSDATETIME()),
(14, 103, 4, N'《深空回响》- 科幻短片电影', N'一部关于孤独宇航员在木卫二发现生命迹象的科幻短片。需要资金完成后期特效制作。', N'/uploads/project_14_cover.jpg', 200000.00, 161920.00, DATEADD(DAY, 15, SYSDATETIME()), 1, DATEADD(DAY, -15, SYSDATETIME()));
SET IDENTITY_INSERT [project] OFF;
SET IDENTITY_INSERT [project_reward] ON;
INSERT INTO [project_reward] (id, project_id, title, description, amount, stock, image_url) VALUES

(1001, 10, N'【早鸟价】电子日历 x1', N'比零售价优惠 30%！', 99.00, 200, N'/uploads/reward_10_1.jpg'),
(1002, 10, N'【标准价】电子日历 x1', N'标准零售套餐。', 129.00, NULL, N'/uploads/reward_10_1.jpg'),
(1003, 10, N'【豪华版】电子日历 x1 + 定制皮套', N'包含一台日历和专属定制真皮保护套。', 299.00, 100, N'/uploads/reward_10_2.jpg'),

(1101, 11, N'【数字版】游戏激活码', N'获取 Steam 平台游戏激活码一份。', 50.00, NULL, N'/uploads/reward_11_1.jpg'),
(1102, 11, N'【数字画册版】激活码 + 电子画册', N'包含游戏激活码和高清数字设定集。', 80.00, NULL, N'/uploads/reward_11_2.jpg'),
(1103, 11, N'【实体收藏版】', N'包含实体游戏光盘、设定集、原声带CD和主题T恤。', 500.00, 500, N'/uploads/reward_11_3.jpg'),
(1104, 11, N'【写入感谢名单】', N'你的名字将出现在游戏片尾的“特别感谢”名单中！', 2000.00, 100, NULL),
(1105, 11, N'【执行制作人】', N'包含实体收藏版，且你的名字将以“执行制作人”身份出现在片尾！', 50000.00, 5, NULL),

(1201, 12, N'【基础套装】', N'包含一个底座和三个标准模块。', 100.00, 300, N'/uploads/reward_12_1.jpg'),
(1202, 12, N'【完整套装】', N'包含两个底座和所有8种功能模块。', 500.00, 100, N'/uploads/reward_12_2.jpg'),

(1301, 13, N'【数字专辑】', N'专辑上线后第一时间获取高品质数字版。', 80.00, NULL, N'/uploads/reward_13_1.jpg'),
(1302, 13, N'【签名实体CD】', N'包含签名版实体CD，以及感谢卡。', 250.00, 200, N'/uploads/reward_13_2.jpg'),

(1401, 14, N'【高清数字版】', N'影片完成后发送 4K 高清数字版观看链接。', 120.00, NULL, NULL),
(1402, 14, N'【蓝光实体版 + 海报】', N'包含蓝光光盘和主创签名海报。', 300.00, 500, N'/uploads/reward_14_1.jpg'),
(1403, 14, N'【片尾感谢】', N'你的名字将出现在片尾“众筹支持者”名单中。', 1500.00, 100, NULL),
(1404, 14, N'【副制片人】', N'以“副制片人”身份出现在片尾，并受邀参加线下首映礼。', 10000.00, 10, NULL),
(1405, 14, N'【联合制片人】', N'以“联合制片人”身份出现在片头和片尾，深度参与项目。', 50000.00, 3, NULL);
SET IDENTITY_INSERT [project_reward] OFF;
SET IDENTITY_INSERT [backing] ON;
INSERT INTO [backing] (id, backer_id, project_id, reward_id, backing_amount, status, create_time) VALUES

(3001, 104, 10, 1001, 99.00, 1, DATEADD(DAY, -2, SYSDATETIME())),  -- Charlie (已支付)
(3002, 105, 10, 1003, 299.00, 1, DATEADD(DAY, -1, SYSDATETIME())),  -- Dave (已支付)
(3003, 106, 10, 1001, 99.00, 0, SYSDATETIME()),                         -- Eve (待支付)
(3004, 104, 10, 1002, 129.00, 2, DATEADD(DAY, -1, SYSDATETIME())), -- Charlie (已取消)

(3005, 104, 11, 1102, 80.00, 1, DATEADD(DAY, -30, SYSDATETIME())),  -- Charlie (已支付)
(3006, 105, 11, 1103, 500.00, 1, DATEADD(DAY, -25, SYSDATETIME())),  -- Dave (已支付)
(3007, 106, 11, 1104, 2000.00, 1, DATEADD(DAY, -20, SYSDATETIME())), -- Eve (已支付)
(3008, 101, 11, 1105, 50000.00, 1, DATEADD(DAY, -15, SYSDATETIME())), -- Admin (已支付)
(3009, 102, 11, 1105, 50000.00, 1, DATEADD(DAY, -12, SYSDATETIME())), -- Alice (已支付)

(3010, 105, 12, 1201, 100.00, 1, DATEADD(DAY, -20, SYSDATETIME())), -- Dave (已支付)
(3011, 106, 12, 1202, 500.00, 1, DATEADD(DAY, -10, SYSDATETIME())), -- Eve (已支付)

(3012, 104, 14, 1402, 300.00, 1, DATEADD(DAY, -14, SYSDATETIME())),  -- Charlie (已支付)
(3013, 106, 14, 1403, 1500.00, 1, DATEADD(DAY, -12, SYSDATETIME())),  -- Eve (已支付)
(3014, 102, 14, 1401, 120.00, 1, DATEADD(DAY, -10, SYSDATETIME())),  -- Alice (已支付)
(3015, 101, 14, 1404, 10000.00, 1, DATEADD(DAY, -8, SYSDATETIME())),   -- Admin (已支付)
(3016, 103, 14, 1405, 50000.00, 1, DATEADD(DAY, -5, SYSDATETIME())),   -- Bob (已支付)
(3017, 105, 14, 1405, 50000.00, 1, DATEADD(DAY, -3, SYSDATETIME())),   -- Dave (已支付)
(3018, 104, 14, 1405, 50000.00, 1, DATEADD(DAY, -1, SYSDATETIME()));
SET IDENTITY_INSERT [backing] OFF;
INSERT INTO [user_favorite] (user_id, project_id, create_time) VALUES
(104, 10, SYSDATETIME()), -- Charlie 收藏了 E-Ink 日历
(104, 14, SYSDATETIME()), -- Charlie 收藏了 科幻短片
(106, 11, SYSDATETIME()), -- Eve 收藏了 像素神域
(102, 14, SYSDATETIME()), -- Alice 收藏了 科幻短片
(101, 10, SYSDATETIME());
SET IDENTITY_INSERT [project_comment] ON;
INSERT INTO [project_comment] (id, project_id, user_id, parent_id, content, like_count, create_time) VALUES

(2001, 10, 104, NULL, N'这个日历支持中文显示吗？看起来很棒！', 1, DATEADD(DAY, -5, SYSDATETIME())),
(2002, 10, 102, 2001, N'支持的！我们内置了多国语言包，包括简体中文。感谢您的支持！', 2, DATEADD(DAY, -4, SYSDATETIME())),
(2003, 10, 105, NULL, N'电池能用多久？详情里好像没写。', 0, DATEADD(DAY, -3, SYSDATETIME())),
(2004, 10, 102, 2003, N'日常使用（每天刷新2-3次）的情况下，一次充电大约可以使用 3-4 周。', 1, DATEADD(DAY, -3, SYSDATETIME())),

(2005, 14, 106, NULL, N'太酷了！预告片的特效看起来非常震撼！', 3, DATEADD(DAY, -10, SYSDATETIME())),
(2006, 14, 104, NULL, N'已经支持了 1500 的档位，希望能早日看到成片。', 1, DATEADD(DAY, -9, SYSDATETIME())),
(2007, 14, 103, 2006, N'万分感谢您的支持！我们正在加紧后期制作，一定不会辜负大家的期待！', 1, DATEADD(DAY, -8, SYSDATETIME())),

(2008, 11, 105, NULL, N'游戏在三天前已经通关了，非常棒！强烈推荐！期待 DLC！', 2, DATEADD(DAY, -3, SYSDATETIME())),
(2009, 11, 103, 2008, N'哈哈，感谢支持！没想到这么快就通关了！DLC 已经在规划中了，敬请期待！', 2, DATEADD(DAY, -2, SYSDATETIME()));
SET IDENTITY_INSERT [project_comment] OFF;
INSERT INTO [project_comment_like] (user_id, comment_id, create_time) VALUES
(106, 2001, DATEADD(DAY, -4, SYSDATETIME())),
(104, 2002, DATEADD(DAY, -4, SYSDATETIME())),
(105, 2002, DATEADD(DAY, -3, SYSDATETIME())),
(105, 2004, DATEADD(DAY, -2, SYSDATETIME())),
(104, 2005, DATEADD(DAY, -10, SYSDATETIME())),
(105, 2005, DATEADD(DAY, -9, SYSDATETIME())),
(102, 2005, DATEADD(DAY, -9, SYSDATETIME())),
(106, 2006, DATEADD(DAY, -8, SYSDATETIME())),
(104, 2007, DATEADD(DAY, -8, SYSDATETIME())),
(106, 2008, DATEADD(DAY, -2, SYSDATETIME())),
(102, 2008, DATEADD(DAY, -2, SYSDATETIME())),
(105, 2009, DATEADD(DAY, -1, SYSDATETIME())),
(106, 2009, DATEADD(DAY, -1, SYSDATETIME()));
SET IDENTITY_INSERT [notification] ON;
INSERT INTO [notification] (id, recipient_id, type, content, link_url, is_read, create_time, sender_id) VALUES

(4001, 103, N'PROJECT_SUCCESS', "恭喜！您的项目 N'《像素神域》- 复古风Roguelike RPG' 已成功达成众筹目标！", N'/project/11', 1, DATEADD(DAY, -10, SYSDATETIME()), NULL),
(4002, 102, N'PROJECT_FAILED', "很遗憾，您的项目 N'模块化磁吸桌面收纳系统' 众筹失败。", N'/project/12', 1, DATEADD(DAY, -5, SYSDATETIME()), NULL),
(4003, 102, N'PROJECT_APPROVED', "您的项目 N'E-Ink 电子墨水屏智能日历' 已通过审核，并已开始众筹！", N'/project/10', 1, DATEADD(DAY, -3, SYSDATETIME()), NULL),
(4004, 106, N'PROJECT_PENDING', "您的项目 N'《城市边缘》- 我的第一张独立民谣专辑' 已提交，正在等待管理员审核。", N'/project/13', 0, SYSDATETIME(), NULL),

(4005, 102, N'NEW_PROJECT_COMMENT', "用户 N'charlie' 在您的项目 N'E-Ink 电子墨水屏智能日历' 下发表了评论。", N'/project/10#comment-2001', 1, DATEADD(DAY, -5, SYSDATETIME()), 104),
(4006, 103, N'NEW_PROJECT_COMMENT', "用户 N'charlie' 在您的项目 N'《深空回响》- 科幻短片电影' 下发表了评论。", N'/project/14#comment-2006', 1, DATEADD(DAY, -9, SYSDATETIME()), 104),
(4007, 105, N'NEW_PROJECT_COMMENT', "用户 N'dave' 在您的项目 N'E-Ink 电子墨水屏智能日历' 下发表了评论。", N'/project/10#comment-2003', 1, DATEADD(DAY, -3, SYSDATETIME()), 105),

(4008, 104, N'NEW_COMMENT_REPLY', "用户 N'alice' 回复了您的评论：N'支持的！我们内置了多国语言包...'", N'/project/10#comment-2002', 1, DATEADD(DAY, -4, SYSDATETIME()), 102),
(4009, 104, N'NEW_COMMENT_REPLY', "用户 N'bob' 回复了您的评论：N'万分感谢您的支持！我们正在加紧...'", N'/project/14#comment-2007', 1, DATEADD(DAY, -8, SYSDATETIME()), 103),
(4010, 105, N'NEW_COMMENT_REPLY', "用户 N'bob' 回复了您的评论：N'哈哈，感谢支持！没想到这么快就...'", N'/project/11#comment-2009', 0, DATEADD(DAY, -2, SYSDATETIME()), 103),

(4011, 104, N'COMMENT_LIKED', "用户 N'eve' 赞了您的评论。", N'/project/10#comment-2001', 1, DATEADD(DAY, -4, SYSDATETIME()), 106),
(4012, 102, N'COMMENT_LIKED', "用户 N'dave' 赞了您的评论。", N'/project/10#comment-2002', 1, DATEADD(DAY, -3, SYSDATETIME()), 105),
(4013, 103, N'COMMENT_LIKED', "用户 N'eve' 赞了您的评论。", N'/project/11#comment-2009', 0, DATEADD(DAY, -1, SYSDATETIME()), 106),
(4014, 106, N'COMMENT_LIKED', "用户 N'admin' 赞了您的评论。", N'/project/14#comment-2005', 0, SYSDATETIME(), 101), -- 假设 admin 刚刚点赞

(4015, 102, N'NEW_BACKING', "用户 N'charlie' 支持了您的项目 N'E-Ink 电子墨水屏智能日历' 99.00 元。", N'/project/10/backers', 1, DATEADD(DAY, -2, SYSDATETIME()), 104),
(4016, 102, N'NEW_BACKING', "用户 N'dave' 支持了您的项目 N'E-Ink 电子墨水屏智能日历' 299.00 元。", N'/project/10/backers', 0, DATEADD(DAY, -1, SYSDATETIME()), 105),
(4017, 103, N'NEW_BACKING', "用户 N'admin' 支持了您的项目 N'《深空回响》- 科幻短片电影' 10000.00 元。", N'/project/14/backers', 1, DATEADD(DAY, -8, SYSDATETIME()), 101);
SET IDENTITY_INSERT [notification] OFF;
UPDATE project SET end_time = DATEADD(DAY, 30, SYSDATETIME()) WHERE status = 1;
