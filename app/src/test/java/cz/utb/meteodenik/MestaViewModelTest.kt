package cz.utb.meteodenik

import cz.utb.meteodenik.data.DuvodSelhani
import cz.utb.meteodenik.data.nastaveni.Jednotka
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.model.MestoSPocasim
import cz.utb.meteodenik.model.NalezeneMesto
import cz.utb.meteodenik.ui.mesta.MestaViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MestaViewModelTest {

    private val zlin = MestoSPocasim(Mesto(1, "Zlín", 49.2265, 17.6707))

    // viewModelScope běží na Dispatchers.Main – v JVM testu ho musíme nahradit.
    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun uspesnaObnova_zobraziMestaBezChyby() = runTest {
        val repo = FakeMeteoRepository(listOf(zlin))
        val vm = MestaViewModel(repo, FakeNastaveni(), FakePlanovac())

        val stav = vm.uiState.value
        assertEquals(listOf(zlin), stav.mesta)
        assertNull(stav.chyba)
        assertFalse(stav.nacitaSe)
        assertEquals(1, repo.pocetObnov)
    }

    @Test
    fun offline_ponechaData_aUkazeDuvod() = runTest {
        val repo = FakeMeteoRepository(listOf(zlin)).apply {
            vysledekObnovy = DuvodSelhani.BEZ_PRIPOJENI
        }
        val vm = MestaViewModel(repo, FakeNastaveni(), FakePlanovac())

        val stav = vm.uiState.value
        assertEquals(listOf(zlin), stav.mesta)          // ne prázdná obrazovka
        assertEquals(DuvodSelhani.BEZ_PRIPOJENI, stav.chyba)
        assertFalse(stav.nacitaSe)
    }

    @Test
    fun zmenaVDatabazi_seProjeviBezObnovy() = runTest {
        val repo = FakeMeteoRepository(listOf(zlin))
        val vm = MestaViewModel(repo, FakeNastaveni(), FakePlanovac())

        repo.pridejMesto(NalezeneMesto("Brno", null, null, 49.1952, 16.6080))

        assertEquals(listOf("Zlín", "Brno"), vm.uiState.value.mesta.map { it.mesto.nazev })
        assertEquals(1, repo.pocetObnov)
    }

    @Test
    fun prepnutiJednotky_seUlozi() = runTest {
        val nastaveni = FakeNastaveni()
        val vm = MestaViewModel(FakeMeteoRepository(), nastaveni, FakePlanovac())

        vm.prepniJednotku()

        assertEquals(Jednotka.FAHRENHEIT, nastaveni.jednotka.value)
        assertEquals(Jednotka.FAHRENHEIT, vm.uiState.value.jednotka)
    }
}
