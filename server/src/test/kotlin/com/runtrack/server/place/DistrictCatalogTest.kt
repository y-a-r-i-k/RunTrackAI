package com.runtrack.server.place

import com.runtrack.domain.model.GeoPoint
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class DistrictCatalogTest {

    /** Квадрат с дыркой, остров справа от него и сосед с общей границей. */
    private val districts = DistrictCatalog(
        sequenceOf(
            "# комментарий",
            "1\t10\tHole\tru=Дырка\t0 0,4 0,4 4,0 4,0 0|1 1,3 1,3 3,1 3,1 1|9 0,10 0,10 1,9 1,9 0",
            "2\t10\tNeighbour\t\t4 0,6 0,6 4,4 4,4 0",
        ),
    )

    private fun at(longitude: Double, latitude: Double): Int? = districts.find(GeoPoint(latitude, longitude))?.districtId

    @Test
    fun understandsHolesAndIslands() {
        assertEquals(1, at(0.5, 0.5))
        assertEquals(null, at(2.0, 2.0), "дырка")
        assertEquals(1, at(9.5, 0.5), "остров")
        assertEquals(null, at(8.0, 0.5), "между ними")
        assertEquals(1, at(0.5, 1.0), "луч проходит через вершину")
    }

    @Test
    fun sharedBorderBelongsToOneDistrict() {
        assertEquals(1, at(3.999, 2.0))
        assertEquals(2, at(4.0, 2.0))
    }

    /** Ошибка в настоящем файле не дала бы серверу запуститься. */
    @Test
    fun bundledFileMatchesCities() {
        assertEquals(31, DistrictCatalog.bundled.cityIds.size)
        DistrictCatalog.bundled.cityIds.forEach { assertNotNull(CityCatalog.bundled.find(it), "$it") }
    }
}
