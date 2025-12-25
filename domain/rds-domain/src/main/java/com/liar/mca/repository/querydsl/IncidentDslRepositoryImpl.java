package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.Incident;
import com.liar.mca.domain.Member;
import com.liar.mca.domain.QIncident;
import com.liar.mca.domain.QMember;
import com.liar.mca.enums.incident.IncidentStatusType;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.List;

import static com.liar.mca.domain.QIncident.incident;

@RequiredArgsConstructor
public class IncidentDslRepositoryImpl implements IncidentDslRepository {
    private final JPAQueryFactory jpaQueryFactory;
    private final EntityManager em;

    @Override
    public Page<Incident> findAllForPageList(Pageable pageable) {
        QIncident incident = QIncident.incident;

        JPAQuery<Incident> query = jpaQueryFactory
                .select(incident)
                .from(incident)
                .leftJoin(incident.client)
                .leftJoin(incident.investigator)
                .where(incident.deleted.eq(false))
                ;

        List<Incident> content = query.offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(incident.updatedAt.desc())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory.select(incident.countDistinct())
                .from(incident)
                .where(incident.deleted.eq(false));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Page<Incident> findByClientAndNotDeleted(Member client, Pageable pageable) {
        QIncident incident = QIncident.incident;

        JPAQuery<Incident> query = jpaQueryFactory
                .select(incident)
                .from(incident)
                .leftJoin(incident.client)
                .leftJoin(incident.investigator)
                .where(incident.client.eq(client)
                        .and(incident.deleted.eq(false)));

        List<Incident> content = query.offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(incident.updatedAt.desc())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory.select(incident.countDistinct())
                .from(incident)
                .where(incident.client.eq(client)
                        .and(incident.deleted.eq(false)));

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    @Override
    public Page<Incident> findByInvestigatorAndNotDeleted(Member investigator, IncidentStatusType statusType, Pageable pageable) {
        QIncident incident = QIncident.incident;

        JPAQuery<Incident> query = jpaQueryFactory
                .select(incident)
                .from(incident)
                .leftJoin(incident.client).fetchJoin()
                .leftJoin(incident.investigator).fetchJoin()
                .where(
                        incident.investigator.eq(investigator)
                        .and(incident.deleted.eq(false))
                        .and(isEqualStatusType(statusType))
                );

        List<Incident> content = query.offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .orderBy(incident.updatedAt.desc())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory.select(incident.countDistinct())
                .from(incident)
                .where(incident.investigator.eq(investigator)
                        .and(incident.deleted.eq(false))
                        .and(isEqualStatusType(statusType))
                );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private BooleanExpression isEqualStatusType(IncidentStatusType statusType) {
        return statusType != null ? incident.status.eq(statusType) : null;
    }
}
