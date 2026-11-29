package interfaz;
import modelo.*;
import negocio.*;

public class PruebaFlujo {
    private static int total;
    private static void comprobar(boolean ok,String mensaje) {
        if(!ok) throw new AssertionError(mensaje);
        total++; System.out.println("OK: "+mensaje);
    }
    interface Accion { void ejecutar() throws ReglaNegocioException; }
    private static void debeFallar(Accion a,String mensaje) throws Exception {
        try { a.ejecutar(); throw new AssertionError("Debia fallar: "+mensaje); }
        catch(ReglaNegocioException e) { comprobar(true,mensaje); }
    }
    public static void main(String[] args) throws Exception {
        SistemaReVive s=DatosPrueba.crear(); int t=s.getAhora();
        debeFallar(()->s.registrar(-5,60),"Rechaza cantidad negativa");
        s.registrar(20,60); Oferta o=s.getOferta();
        comprobar(o.calcularDisponible()==20,"M1: disponibilidad inicial 20 kg");
        comprobar(!s.evaluacion.asignable(o,t),"M2: no asigna oferta sin evaluar");
        s.evaluacion.evaluar(o,true,true,true,t);
        comprobar(o.getEstado().equals(Oferta.EVALUADA),"M2: oferta evaluada");
        comprobar(s.evaluacion.prioridad(o,t).equals("Critica"),"M2: prioridad critica");
        var ranking=s.asignaciones.ranking(o,s.getReceptores(),t);
        comprobar(ranking.size()==2,"M3: excluye receptor incompatible");
        Receptor r=ranking.get(0);
        comprobar(s.asignaciones.puntaje(o,r,t)==100,"M3: mejor receptor 100 puntos");
        debeFallar(()->s.asignaciones.proponer(o,r,21,t),"M3: bloquea cantidad superior a oferta");
        Asignacion a=s.asignaciones.proponer(o,r,20,t);
        comprobar(o.calcularDisponible()==0,"M3: propuesta reserva 20 kg");
        s.asignaciones.confirmar(o,a,t,30);
        comprobar(o.getEstado().equals(Oferta.TOTAL),"M3: asignacion total");
        debeFallar(()->s.logistica.entregar(o,a,18,t,5),"M4: bloquea entrega sin retiro");
        s.logistica.programar(o,a,t,t);
        debeFallar(()->s.logistica.retirar(o,a,21,t),"M4: bloquea retiro mayor que asignacion");
        s.logistica.retirar(o,a,19,t);
        debeFallar(()->s.logistica.entregar(o,a,20,t,5),"M4: bloquea entrega mayor que retiro");
        s.logistica.entregar(o,a,18,t,5);
        comprobar(s.logistica.porcentajeMerma(a)==10 && a.isIncidenteAbierto(),"M4: merma 10%, incidente abierto");
        debeFallar(()->s.logistica.cerrar(o,a,t,5),"M4: bloquea cierre con incidente abierto");
        s.logistica.resolver(o,a,"Dos kg no entregados",t);
        s.logistica.cerrar(o,a,t,5);
        comprobar(o.getEstado().equals(Oferta.CERRADA),"M4: oferta cerrada");
        comprobar(s.indicadores.aprovechamiento(o)==90,"M5: aprovechamiento 90%");
        comprobar(!s.indicadores.alerta(90)&&s.indicadores.alerta(60),"M5: umbral de alerta");
        comprobar(o.getHistorial().size()>=8,"M5: historial de eventos");
        SistemaReVive otro=DatosPrueba.crear(); otro.registrar(20,60); Oferta otra=otro.getOferta(); int h=otro.getAhora(); otro.evaluacion.evaluar(otra,true,true,true,h); Asignacion p=otro.asignaciones.proponer(otra,otro.getReceptores().get(0),20,h); otro.avanzar(30);
        comprobar(p.getEstado().equals("Expirada") && otra.calcularDisponible()==20,"M1/M3: propuesta expira y libera saldo"); otro.avanzar(30);
        comprobar(otra.getEstado().equals(Oferta.VENCIDA),"M1: oferta vencida");
        System.out.println("TOTAL: "+total+" pruebas aprobadas");
    }
}
