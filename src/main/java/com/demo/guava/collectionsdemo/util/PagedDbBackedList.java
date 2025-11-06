package com.demo.guava.collectionsdemo.util;

import com.google.common.collect.AbstractIterator;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import javax.annotation.Nonnull;
import java.util.Iterator;
import java.util.function.Function;

/**
 * Lazy-loading iterator that fetches data from database in batches.
 * For processing large datasets without loading everything into memory.
 */
@RequiredArgsConstructor
public class PagedDbBackedList<T> implements Iterable<T> {

    private final Function<Pageable, Page<T>> pageLoader;
    private final int pageSize;

    @Override
    @Nonnull
    public Iterator<T> iterator() {
        return new PagedIterator();
    }

    /**
     * Custom Lazy loading iterator
     */
    private class PagedIterator extends AbstractIterator<T> {
        private int currentPage = 0;
        private Iterator<T> currentPageIterator;
        private boolean hasMorePages = true;

        @Override
        protected T computeNext() {
            // If current page has more elements, return next
            if (currentPageIterator != null && currentPageIterator.hasNext()) {
                return currentPageIterator.next();
            }

            // If no more pages, we're done
            if (!hasMorePages) {
                // this method should be called per contract, but just in case when it's the end of data
                return endOfData();
            }

            // Loading next page
            Page<T> page = pageLoader.apply(PageRequest.of(currentPage, pageSize));
            currentPageIterator = page.getContent().iterator();
            hasMorePages = page.hasNext();
            currentPage++;

            // If page is empty, we're done
            if (!currentPageIterator.hasNext()) {
                return endOfData();
            }

            return currentPageIterator.next();
        }
    }

    /**
     * Estimate total count (makes one query to get total pages)
     */
    public long estimateSize() {
        Page<T> firstPage = pageLoader.apply(PageRequest.of(0, pageSize));
        return firstPage.getTotalElements();
    }
}

