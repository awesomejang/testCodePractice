package com.liar.mca.repository.querydsl;

import com.liar.mca.domain.QSpecialties;
import com.liar.mca.domain.Specialties;
import com.querydsl.core.BooleanBuilder;
import com.querydsl.core.types.OrderSpecifier;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.util.StringUtils;

import java.util.ArrayList;

import java.util.List;

@RequiredArgsConstructor
public class SpecialtiesDslRepositoryImpl implements SpecialtiesDslRepository {
    private final JPAQueryFactory jpaQueryFactory;
    private final EntityManager em;

    @Override
    public Page<Specialties> findAllForPageWithSearch(String name, Pageable pageable) {
        QSpecialties specialties = QSpecialties.specialties;

        JPAQuery<Specialties> query = jpaQueryFactory
                .select(specialties)
                .from(specialties)
                .where(
                        specialties.isDeleted.eq(false),
                        nameContains(name)
                )
                .orderBy(specialties.createdAt.desc());

        List<Specialties> content = query.offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetch();

        JPAQuery<Long> countQuery = jpaQueryFactory.select(specialties.countDistinct())
                .from(specialties)
                .where(
                        specialties.isDeleted.eq(false),
                        nameContains(name)
                );

        return PageableExecutionUtils.getPage(content, pageable, countQuery::fetchOne);
    }

    private BooleanExpression nameContains(String name) {
        return StringUtils.hasText(name) ? QSpecialties.specialties.name.containsIgnoreCase(name) : null;
    }
}