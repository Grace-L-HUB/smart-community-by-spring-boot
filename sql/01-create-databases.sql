-- ============================================================
-- 小区服务平台 · 各微服务独立数据库初始化
-- 遵循按领域边界拆分数据库，服务之间不跨库直连，仅通过领域事件协作
-- 由 docker-compose 挂载到 /docker-entrypoint-initdb.d 首次启动时执行
-- ============================================================

CREATE DATABASE IF NOT EXISTS `sc_auth`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS `sc_property`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS `sc_community`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS `sc_message`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS `sc_security`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

CREATE DATABASE IF NOT EXISTS `sc_statistics`
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
