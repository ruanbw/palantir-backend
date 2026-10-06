//package com.palantir.backend.service;
//
//import com.palantir.backend.PalantirApplication;
//import com.palantir.backend.entity.member.Member;
//import com.palantir.backend.entity.member.MemberAccountKind;
//import com.palantir.backend.entity.member.MemberStatus;
//import org.junit.jupiter.api.Test;
//import org.springframework.boot.test.context.SpringBootTest;
//import org.springframework.test.context.ActiveProfiles;
//import org.springframework.transaction.annotation.Transactional;
//
//import org.springframework.beans.factory.annotation.Autowired;
//
//import java.math.BigDecimal;
//
//import static org.junit.jupiter.api.Assertions.*;
//
//@SpringBootTest(classes = PalantirApplication.class)
//@ActiveProfiles("local")
////@Transactional
//class MemberServiceIntegrationTest {
//
//    @Autowired
//    private MemberService memberService;
//
//    @Test
//    void testCreateFormalMember_thenCreateTestMemberWithInvitationCode() {
//        // ====== 第一步：新增会员1（正式用户）======
//        Member member1 = new Member();
//        member1.setUsername("qwe");
//        member1.setPassword("123456");
//        member1.setTradePassword("123456");
//        member1.setMobile("1380000");
//        member1.setAccountKind(MemberAccountKind.formal.getValue());
//
//        Member created1 = memberService.createMember(member1, false);
//
//        // 验证会员1创建成功
//        assertNotNull(created1, "会员1创建失败");
//        assertNotNull(created1.getId(), "会员1 ID不应为空");
//        assertEquals(MemberAccountKind.formal.getValue(), created1.getAccountKind(),
//                "会员1应为正式用户");
//        assertEquals(MemberStatus.normal.getValue(), created1.getStatus(),
//                "会员1状态应为normal");
//        assertNotNull(created1.getPassword(), "密码应已加密");
//        assertNotEquals("123456", created1.getPassword(), "密码不应为明文");
//        assertEquals(new BigDecimal("100"), BigDecimal.valueOf(created1.getReputation()),
//                "信誉值默认应为100");
//
//        // ====== 第二步：通过用户名查找会员1（模拟邀请码查找）======
//        Member inviter = memberService.getByUsername(member1.getUsername());
//        assertNotNull(inviter, "应能通过用户名找到会员1");
//        assertEquals(created1.getId(), inviter.getId());
//
//        // ====== 第三步：新增会员2（测试用户，邀请码为会员1的用户名）======
//        Member member2 = new Member();
//        member2.setUsername("qwe1");
//        member2.setPassword("123456");
//        member2.setTradePassword("123456");
//        member2.setMobile("1390000");
//        member2.setAccountKind(MemberAccountKind.test.getValue());
//        // 邀请码即会员1的用户名，对应设置 parentMemberId 为会员1的ID
//        member2.setParentMemberId(inviter.getId());
//        member2.setAgentUserId(inviter.getAgentUserId());
//
//        Member created2 = memberService.createMember(member2, false);
//
//        // 验证会员2创建成功
//        assertNotNull(created2, "会员2创建失败");
//        assertNotNull(created2.getId(), "会员2 ID不应为空");
//        assertEquals(MemberAccountKind.test.getValue(), created2.getAccountKind(),
//                "会员2应为测试用户");
//        assertEquals(MemberStatus.normal.getValue(), created2.getStatus(),
//                "会员2状态应为normal");
//        assertEquals(inviter.getId(), created2.getParentMemberId(),
//                "会员2的上级会员应为会员1");
//
//        // 验证会员2可以再次通过用户名查到，且邀请关系正确
//        Member found2 = memberService.getByUsername(member2.getUsername());
//        assertNotNull(found2);
//        assertEquals(inviter.getId(), found2.getParentMemberId(),
//                "通过用户名查询后，邀请关系应保持一致");
//    }
//}
