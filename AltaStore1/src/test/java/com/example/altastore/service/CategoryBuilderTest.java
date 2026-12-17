package com.example.altastore.service;
import com.example.altastore.entity.Category;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
class CategoryBuilderTest {
    private Category category(long id, Category parent) {
        Category c=new Category(); c.setCategoryId(id); c.setCategoryName("Category "+id); c.setParentCategory(parent); return c;
    }
    @Test void buildsDeepTreeWithSiblingsInAnyInputOrder() {
        Category a=category(1,null), b=category(2,a), c=category(3,b), d=category(4,c), e=category(5,a);
        var roots=CategoryBuilder.buildHierarchy(List.of(d,e,c,b,a));
        assertEquals(1,roots.size());
        assertEquals(2,roots.get(0).children().size());
        assertEquals(4L,roots.get(0).children().get(1).children().get(0).children().get(0).id());
        assertEquals(2,CategoryBuilder.buildHierarchy(List.of(d,e,c,b,a)).get(0).children().size());
    }
}
