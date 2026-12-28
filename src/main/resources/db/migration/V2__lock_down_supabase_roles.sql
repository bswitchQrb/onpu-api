-- Supabase は、public スキーマのテーブルを Data API（公開キーで誰でも呼べる API）用のロールに全部許可する。
-- このアプリは Data API を使わないので、設定で有効になっても users などを読み書きされないように塞いでおく。
-- API はテーブルの所有者として接続しているので、RLS を有効にしても影響を受けない。

ALTER TABLE users ENABLE ROW LEVEL SECURITY;
ALTER TABLE answer_logs ENABLE ROW LEVEL SECURITY;

-- anon / authenticated は Supabase にだけあるロール。ローカルや CI の PostgreSQL には無いので、あるときだけ外す
DO $$
DECLARE
    api_role TEXT;
BEGIN
    FOR api_role IN SELECT rolname FROM pg_roles WHERE rolname IN ('anon', 'authenticated') LOOP
        EXECUTE format('REVOKE ALL ON ALL TABLES IN SCHEMA public FROM %I', api_role);
        EXECUTE format('REVOKE ALL ON ALL SEQUENCES IN SCHEMA public FROM %I', api_role);
        -- これから作るテーブルにも、自動で許可が付かないようにする
        EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON TABLES FROM %I', api_role);
        EXECUTE format('ALTER DEFAULT PRIVILEGES IN SCHEMA public REVOKE ALL ON SEQUENCES FROM %I', api_role);
    END LOOP;
END
$$;
