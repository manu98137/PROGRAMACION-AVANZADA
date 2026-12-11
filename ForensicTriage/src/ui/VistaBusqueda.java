package ui;

import javax.swing.*;
import java.awt.*;

/** Pantalla "Búsqueda binaria": se ve cómo en cada paso se descarta la mitad de la lista. */
public class VistaBusqueda extends JPanel {
    private final Modelo m;
    private final CampoTexto campo = new CampoTexto("EV-06", 14);
    private final Banner banner = new Banner();
    private final VisorBusqueda visor = new VisorBusqueda();

    public VistaBusqueda(Modelo m) {
        this.m = m;
        setOpaque(false);
        setLayout(new BorderLayout(0, 14));

        Tarjeta entrada = new Tarjeta(Tema.ACENTO);
        entrada.setLayout(new BorderLayout(18, 0));
        JPanel textos = new JPanel(new GridLayout(2, 1, 0, 2));
        textos.setOpaque(false);
        textos.add(Tema.etiqueta("Buscar una evidencia por su ID", Tema.fb(17), Tema.TEXTO));
        textos.add(Tema.etiqueta("Se ordena la lista por ID y se mira siempre la casilla del medio. Prueba EV-06 (existe) y EV-99 (no existe).", Tema.f(12), Tema.APAGADO));
        JPanel controles = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        controles.setOpaque(false);
        BotonRedondo buscar = new BotonRedondo("Buscar", Tema.ACENTO, BotonRedondo.Tipo.RELLENO);
        buscar.addActionListener(e -> buscar());
        campo.addActionListener(e -> buscar());
        controles.add(campo);
        controles.add(buscar);
        entrada.add(textos, BorderLayout.CENTER);
        entrada.add(controles, BorderLayout.EAST);

        JPanel arriba = new JPanel(new BorderLayout(0, 14));
        arriba.setOpaque(false);
        arriba.add(entrada, BorderLayout.NORTH);
        arriba.add(banner, BorderLayout.CENTER);
        add(arriba, BorderLayout.NORTH);

        Tarjeta pasos = new Tarjeta();
        pasos.setLayout(new BorderLayout(0, 8));
        JPanel cab = new JPanel(new GridLayout(2, 1));
        cab.setOpaque(false);
        cab.add(Tema.etiqueta("Paso a paso", Tema.fb(16), Tema.TEXTO));
        cab.add(Tema.etiqueta("Azul claro = zona donde aún puede estar · casilla brillante = la que se comprueba · apagadas = ya descartadas", Tema.f(12), Tema.APAGADO));
        pasos.add(cab, BorderLayout.NORTH);
        pasos.add(Tema.scroll(visor), BorderLayout.CENTER);
        add(pasos, BorderLayout.CENTER);

        m.alCambiar(this::refrescar);
        refrescar();
    }

    private void buscar() {
        if (m.tamanio() == 0) {
            Dialogos.aviso(this, "Sin evidencias", "Carga primero un CSV o un ejemplo para poder buscar.");
            return;
        }
        String id = campo.getText().trim();
        if (id.isEmpty()) {
            Dialogos.aviso(this, "Falta el ID", "Escribe el ID que quieres buscar, por ejemplo EV-03.");
            return;
        }
        m.buscar(id);
    }

    private void refrescar() {
        Modelo.Busqueda b = m.ultimaBusqueda();
        visor.setDatos(b);
        if (b == null) {
            banner.set(Tema.ACENTO, "Escribe un ID y pulsa Buscar", "Verás cuántas casillas hace falta mirar.");
        } else if (b.encontrada != null) {
            String comp = b.comparaciones + (b.comparaciones == 1 ? " comparación" : " comparaciones");
            banner.set(Tema.VERDE, "Encontrada en " + comp + ": " + b.encontrada.getId() + " · " + b.encontrada.getNombre(),
                    "Una búsqueda normal (lineal) habría mirado hasta " + b.total + " evidencias; la binaria solo ha necesitado " + b.comparaciones + ".");
        } else {
            banner.set(Tema.ROJO, "No existe ninguna evidencia con el ID " + b.id,
                    "Se han hecho " + b.comparaciones + (b.comparaciones == 1 ? " comparación" : " comparaciones") + " antes de descartar toda la lista.");
        }
    }
}
