package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.InvestigatorProfile;
import com.liar.mca.domain.InvestigatorSpecialties;
import com.liar.mca.domain.QInvestigatorProfile;
import com.liar.mca.domain.QInvestigatorSpecialties;
import com.liar.mca.domain.QMember;
import com.liar.mca.domain.QSpecialties;
import com.liar.mca.enums.investigator.InvestigatorStatus;
import com.liar.mca.enums.member.MemberRoleType;
import com.liar.mca.enums.member.MemberStatusType;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class InvestigatorProfileDslRepositoryImpl implements InvestigatorProfileDslRepository {

    private final JPAQueryFactory queryFactory;

    @Override
    public Page<InvestigatorProfile> findAvailableInvestigators(Long specialtyIdx, Pageable pageable) {
        QInvestigatorProfile investigatorProfile = QInvestigatorProfile.investigatorProfile;
        QMember member = QMember.member;
        QInvestigatorSpecialties investigatorSpecialties = QInvestigatorSpecialties.investigatorSpecialties;

        JPAQuery<InvestigatorProfile> query = queryFactory
                .selectFrom(investigatorProfile)
                .leftJoin(investigatorProfile.member, member).fetchJoin()
                .where(
                        member.role.eq(MemberRoleType.INVESTIGATOR),
                        member.status.eq(MemberStatusType.ACTIVE),
                        investigatorProfile.status.eq(InvestigatorStatus.ACTIVE),
                        specialtyCondition(specialtyIdx, investigatorProfile)
                )
                .orderBy(investigatorProfile.createdAt.desc());

        List<InvestigatorProfile> content = query
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = queryFactory
                .select(investigatorProfile.count())
                .from(investigatorProfile)
                .leftJoin(investigatorProfile.member, member)
                .where(
                        member.role.eq(MemberRoleType.INVESTIGATOR),
                        member.status.eq(MemberStatusType.ACTIVE),
                        investigatorProfile.status.eq(InvestigatorStatus.ACTIVE),
                        specialtyCondition(specialtyIdx, investigatorProfile)
                );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private BooleanExpression specialtyCondition(Long specialtyIdx, QInvestigatorProfile investigatorProfile) {
        if (specialtyIdx == null) {
            return null; // 전문분야 조건 없음 (모든 조사관 조회)
        }

        QInvestigatorSpecialties investigatorSpecialties = QInvestigatorSpecialties.investigatorSpecialties;

        return queryFactory
                .selectFrom(investigatorSpecialties)
                .where(
                        investigatorSpecialties.investigator.eq(investigatorProfile.member),
                        investigatorSpecialties.specialty.idx.eq(specialtyIdx),
                        investigatorSpecialties.isDeleted.eq(false)
                )
                .exists();
    }

    @Override
    public Map<Long, List<InvestigatorSpecialties>> findInvestigatorSpecialtiesByInvestigatorIds(List<Long> investigatorIds) {
        QInvestigatorSpecialties investigatorSpecialties = QInvestigatorSpecialties.investigatorSpecialties;
        QSpecialties specialties = QSpecialties.specialties;

        List<InvestigatorSpecialties> specialtiesList = queryFactory
                .selectFrom(investigatorSpecialties)
                .leftJoin(investigatorSpecialties.specialty, specialties).fetchJoin()
                .where(
                        investigatorSpecialties.investigator.idx.in(investigatorIds),
                        investigatorSpecialties.isDeleted.eq(false)
                )
                .fetch();

        return specialtiesList.stream()
                .collect(Collectors.groupingBy(
                        spec -> spec.getInvestigator().getIdx()
                ));
    }
}