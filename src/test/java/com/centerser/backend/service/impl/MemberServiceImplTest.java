package com.centerser.backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import org.junit.jupiter.api.Test;

import com.centerser.backend.entity.member.Member;
import com.centerser.backend.entity.member.dto.UpdateMemberDto;

import java.io.Serializable;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class MemberServiceImplTest {

    @Test
    void recordLoginKeepsUpdateAtUnchanged() {
        TestMemberServiceImpl memberService = new TestMemberServiceImpl();
        memberService.failOnUpdateById = true;

        memberService.recordLogin(1L, "127.0.0.1");

        assertNotNull(memberService.updateWrapper, "recordLogin should use an explicit update wrapper");
        String sqlSet = memberService.updateWrapper.getSqlSet();
        assertTrue(sqlSet.contains("update_at = update_at"), sqlSet);
    }

    @Test
    void updateMemberSetsUpdateAt() {
        TestMemberServiceImpl memberService = new TestMemberServiceImpl();
        Member existing = new Member();
        existing.setId(1L);
        memberService.existing = existing;

        UpdateMemberDto dto = new UpdateMemberDto();
        dto.setId(1L);
        dto.setVipLevel(2L);

        assertTrue(memberService.updateMember(dto));
        assertNotNull(memberService.updatedById.getUpdateAt());
    }

    private static class TestMemberServiceImpl extends MemberServiceImpl {
        private boolean failOnUpdateById;
        private Member existing;
        private Member updatedById;
        private Wrapper<Member> updateWrapper;

        @Override
        public Member getById(Serializable id) {
            return existing;
        }

        @Override
        public boolean update(Wrapper<Member> updateWrapper) {
            this.updateWrapper = updateWrapper;
            return true;
        }

        @Override
        public boolean updateById(Member entity) {
            if (failOnUpdateById) {
                fail("recordLogin should use an explicit update wrapper");
            }
            this.updatedById = entity;
            return true;
        }
    }
}
