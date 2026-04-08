package io.knowledge_copilot.data.repository.specification;

import io.knowledge_copilot.data.dto.enums.VectorType;
import org.springframework.ai.model.transformer.KeywordMetadataEnricher;
import org.springframework.ai.vectorstore.filter.Filter;
import org.springframework.ai.vectorstore.filter.FilterExpressionBuilder;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static io.knowledge_copilot.data.constant.VectorMetadataAttribute.*;

//todo refactoring
public class VectorExpressionFilterBuilder {
    private final FilterExpressionBuilder filterExpressionBuilder = new FilterExpressionBuilder();
    private final List<FilterExpressionBuilder.Op> operationList = new ArrayList<>();

    public VectorExpressionFilterBuilder type(VectorType type) {
        if (type != null) {
            operationList.add(filterExpressionBuilder.eq(TYPE, type.name()));
        }
        return this;
    }

    public VectorExpressionFilterBuilder groups(Collection<String> ldapGroupNameCollection) {
        if (CollectionUtils.isEmpty(ldapGroupNameCollection)) {
            throw new AccessDeniedException("ldap information is empty");
        }

        buildIn(ldapGroupNameCollection.toArray(String[]::new), GROUPS).ifPresent(operationList::add);
        return this;
    }

    public VectorExpressionFilterBuilder tags(Collection<String> tags) {
        buildIn(tags.toArray(String[]::new), TAGS).ifPresent(operationList::add);
        return this;
    }

    public VectorExpressionFilterBuilder keywords(Collection<String> keywords) {
        buildIn(keywords.toArray(String[]::new), KeywordMetadataEnricher.EXCERPT_KEYWORDS_METADATA_KEY).ifPresent(operationList::add);
        return this;
    }

    private <T> Optional<FilterExpressionBuilder.Op> buildIn(T[] values, String key) {
        if (values == null || values.length == 0) {
            return Optional.empty();
        }

        return Optional.of(filterExpressionBuilder.in(key, values));
    }

    public Filter.Expression build() {
        return operationList.stream()
                .reduce(filterExpressionBuilder::and)
                .orElseThrow()
                .build();
    }
}