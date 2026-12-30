package com.dnfapps.arrmatey.discover.model

object DiscoverCatalogPagination {
    const val MAX_PAGE = 500

    fun isValidPage(page: Int): Boolean = page in 1..MAX_PAGE

    fun hasNextPage(
        currentPage: Int,
        totalPages: Int,
    ): Boolean = currentPage in 1 until MAX_PAGE && currentPage < totalPages
}
