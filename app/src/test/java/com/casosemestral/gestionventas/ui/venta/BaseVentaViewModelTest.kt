package com.casosemestral.gestionventas.ui.venta

import android.app.Application
import com.casosemestral.gestionventas.data.local.VentaEntity
import com.casosemestral.gestionventas.data.repository.VentaRepository
import com.casosemestral.gestionventas.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Rule

// Clase base (herencia): concentra la configuración común de todas las pruebas de VentaViewModel.
// Cada archivo de prueba hereda de esta clase y prueba UNA sola responsabilidad del ViewModel.
abstract class BaseVentaViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    protected val application: Application = mockk(relaxed = true)
    protected val repository: VentaRepository = mockk(relaxed = true)
    protected lateinit var viewModel: VentaViewModel

    @Before
    fun setupBase() {
        coEvery { repository.obtenerVentas() } returns flowOf(ventasIniciales())
        viewModel = VentaViewModel(application, repository)
    }

    // Polimorfismo: las clases hijas pueden redefinir qué ventas entrega Room al iniciar
    protected open fun ventasIniciales(): List<VentaEntity> = emptyList()

    protected fun crearVenta(
        id: Int = 1,
        estado: String = ESTADO_BORRADOR,
        codigo: String = "AUT1",
        cliente: String = "Cliente Prueba",
        tipoServicio: String = "Convenio Dental"
    ) = VentaEntity(
        id = id,
        tipoServicio = tipoServicio,
        fechaOperacion = "10/03/2025",
        cliente = cliente,
        monto = 1000.0,
        codigoAutorizacion = codigo,
        observaciones = "",
        respaldoUri = null,
        estado = estado
    )

    protected fun llenarFormularioValido(codigo: String = "AUT-TEST") {
        viewModel.actualizarTipoServicio("Convenio Dental")
        viewModel.actualizarFecha("15/03/2025")
        viewModel.actualizarCliente("Cliente Test")
        viewModel.actualizarMonto("5000")
        viewModel.actualizarCodigo(codigo)
    }
}
