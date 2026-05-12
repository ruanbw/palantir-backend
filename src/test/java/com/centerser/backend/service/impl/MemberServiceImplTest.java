package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;

import com.centerser.backend.entity.member.Member;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class MemberServiceImplTest {

    @Test
    void recordLoginKeepsUpdateAtUnchanged() {
        TestMemberServiceImpl memberService = new TestMemberServiceImpl();

        memberService.recordLogin(1L, "127.0.0.1");

        assertNotNull(memberService.updateWrapper, "recordLogin should use an explicit update wrapper");
        String sqlSet = memberService.updateWrapper.getSqlSet();
        assertTrue(sqlSet.contains("update_at = update_at"), sqlSet);
    }

    private static class TestMemberServiceImpl extends MemberServiceImpl {
        private Wrapper<Member> updateWrapper;

        @Override
        public boolean update(Wrapper<Member> updateWrapper) {
            this.updateWrapper = updateWrapper;
            return true;
        }

        @Override
        public boolean updateById(Member entity) {
            fail("recordLogin should use an explicit update wrapper");
            return false;
        }
    }
}
