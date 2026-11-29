package interfaz;

import modelo.Receptor;
import negocio.GestorResponsables.Funcion;
import negocio.ReglaNegocioException;
import negocio.SistemaReVive;

import java.util.List;
import java.util.Set;

final class DatosPrueba {
    private DatosPrueba() {}

    static SistemaReVive crear() throws ReglaNegocioException {
        var sistema = new SistemaReVive();
        sistema.responsables.guardar("1710034065", "Evaluador de prueba", Funcion.EVALUADOR, true, false);
        sistema.responsables.guardar("1710034073", "Operador de retiro", Funcion.RETIRO, true, false);
        sistema.responsables.guardar("1710034081", "Operador de entrega", Funcion.ENTREGA, true, false);
        sistema.receptores.registrar("Comedor Centro", "Contacto", "Centro", 30,
                Set.of("Pan", "Fruta"), List.of(new Receptor.Franja(960, 1200)));
        sistema.receptores.registrar("Comedor Norte", "Contacto", "Norte", 10,
                Set.of("Pan"), List.of(new Receptor.Franja(960, 1140)));
        sistema.receptores.registrar("Fundación Sur", "Contacto", "Sur", 50,
                Set.of("Lacteos"), List.of(new Receptor.Franja(960, 1200)));
        return sistema;
    }
}
