package estacion.servicio.concurrente;

import java.util.LinkedList;
import java.util.Queue;
import java.util.concurrent.Semaphore;

public class EstacionServicio {

    private final int CAPACIDAD_COLA = 10;
    private final Queue<Auto> colaAutos = new LinkedList<>();

    // Semaforos clasicos de Productor-Consumidor
    private final Semaphore espaciosEnCola = new Semaphore(CAPACIDAD_COLA, true); // "empty"
    private final Semaphore autosEnCola    = new Semaphore(0, true);              // "full"
    private final Semaphore mutexCola      = new Semaphore(1, true);              // "mutex"

    // Semaforo para controlar los 4 surtidores
    private final Semaphore surtidores = new Semaphore(4, true);

    private EstacionView vista;

    public void setVista(EstacionView vista) {
        this.vista = vista;
    }

    // ── Notifica los tres semaforos a la vista ───────────────────────────
    private void notificarSemaforos() {
        if (vista != null) {
            vista.actualizarSemaforos(
                mutexCola.availablePermits(),      // 0 = bloqueado, 1 = libre
                espaciosEnCola.availablePermits(), // empty: espacios libres
                autosEnCola.availablePermits()     // full:  autos listos
            );
        }
    }

    /**
     * PRODUCTOR: El auto entra a la cola de espera.
     */
    public void producirAuto(Auto auto) throws InterruptedException {
        espaciosEnCola.acquire();  // espera si cola llena
        notificarSemaforos();

        mutexCola.acquire();       // entra seccion critica
        notificarSemaforos();

        colaAutos.add(auto);
        if (vista != null) vista.actualizarCola(colaAutos.size());
        System.out.println("[Auto " + auto.getIdAuto() + "] Entro a la cola de espera.");

        mutexCola.release();       // sale seccion critica
        notificarSemaforos();

        autosEnCola.release();     // avisa que hay un auto disponible
        notificarSemaforos();
    }

    /**
     * CONSUMIDOR: El playero toma un auto de la cola.
     */
    public Auto consumirAuto(int idPlayero) throws InterruptedException {
        autosEnCola.acquire();     // espera si cola vacia
        notificarSemaforos();

        mutexCola.acquire();       // entra seccion critica
        notificarSemaforos();

        Auto auto = colaAutos.poll();
        if (vista != null) vista.actualizarCola(colaAutos.size());
        System.out.println("[Playero " + idPlayero + "] Tomo al [Auto " + auto.getIdAuto() + "] de la cola.");

        mutexCola.release();       // sale seccion critica
        notificarSemaforos();

        espaciosEnCola.release();  // libera un espacio
        notificarSemaforos();

        return auto;
    }

    /**
     * Adquiere un surtidor para realizar la carga.
     */
    public void adquirirSurtidor(int idPlayero, int idAuto) throws InterruptedException {
        surtidores.acquire();
        if (vista != null) vista.actualizarSurtidores(4 - surtidores.availablePermits());
        System.out.println("[Playero " + idPlayero + "] Asigno surtidor al [Auto " + idAuto + "].");
    }

    /**
     * Libera el surtidor utilizado.
     */
    public void liberarSurtidor(int idPlayero, int idAuto) {
        surtidores.release();
        if (vista != null) vista.actualizarSurtidores(4 - surtidores.availablePermits());
        System.out.println("[Playero " + idPlayero + "] Libero surtidor del [Auto " + idAuto + "].");
    }
}