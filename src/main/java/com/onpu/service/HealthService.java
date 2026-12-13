package com.onpu.service;

import org.jooq.DSLContext;
import org.springframework.stereotype.Service;

import static com.onpu.jooq.Tables.USERS;

@Service
public class HealthService {

    private final DSLContext dsl;

    public HealthService(DSLContext dsl) {
        this.dsl = dsl;
    }

    /**
     * DB に届くかを確かめる。届かなければ例外が飛ぶ。
     * Supabase の無料プランは「ユーザーの DB の利用」が少ないと一時停止するため、
     * select 1 ではなく実際のテーブルを軽く読む。
     */
    public void checkDatabase() {
        dsl.fetchExists(USERS);
    }
}
