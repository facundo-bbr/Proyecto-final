package AREA67.proyecto;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

public class GestorGuardado {

    private static final String RUTA_GUARDADO = "partida_guardada.json";

    public static class DatosGuardado {
        public float tiempoJuego;
        public float tiempoUltimoJefe;
        public float temporizadorSpawneo;
        public float temporizadorObstaculo;
        public float temporizadorTilin;
        public int nivelesPendientes;

        // Jugador
        public float jugadorX;
        public float jugadorY;
        public int vidaActual;
        public int vidaMaxima;
        public int nivel;
        public float experiencia;
        public float velocidadMovimiento;

        // Arsenal y mejoras
        public Array<DatosArma> arsenal = new Array<>();

        // Entidades
        public Array<DatosEnemigo> enemigos = new Array<>();
        public Array<DatosJefe> jefes = new Array<>();
        public Array<DatosObstaculo> obstaculos = new Array<>();
        public Array<DatosObjetoSuelo> objetosSuelo = new Array<>();
    }

    public static class DatosArma {
        public String tipo;
        public int nivel;
        public int dano;
        public float cooldown;
    }

    public static class DatosEnemigo {
        public String tipo;
        public float x;
        public float y;
        public int vida;
        public int vidaMaxima;
        public float velocidad;
        public boolean mirandoDerecha;
    }

    public static class DatosJefe {
        public float x;
        public float y;
        public float velocidad;
        public int vida;
        public int danoAtaque;
        public boolean atacando;
        public float temporizadorAtaque;
        public float tiempoEstado;
    }

    public static class DatosObstaculo {
        public float x;
        public float y;
        public int vida;
    }

    public static class DatosObjetoSuelo {
        public String tipo;
        public float x;
        public float y;
        public int valor;
        public String variante;
    }

    public static boolean existePartidaGuardada() {
        return Gdx.files.local(RUTA_GUARDADO).exists();
    }

    public static void borrarPartidaGuardada() {
        FileHandle archivo = Gdx.files.local(RUTA_GUARDADO);
        if (archivo.exists()) {
            archivo.delete();
        }
    }

    public static void guardarPartida(
            Personaje jugador,
            float tiempoJuego,
            float tiempoUltimoJefe,
            float temporizadorSpawneo,
            float temporizadorObstaculo,
            float temporizadorTilin,
            Array<Enemigos> listaEnemigos,
            Array<Jefe> listaJefes,
            Array<Obstaculos> listaObstaculos,
            Array<ObjetoSuelo> listaObjetosSuelo
    ) {
        DatosGuardado datos = new DatosGuardado();
        datos.tiempoJuego = tiempoJuego;
        datos.tiempoUltimoJefe = tiempoUltimoJefe;
        datos.temporizadorSpawneo = temporizadorSpawneo;
        datos.temporizadorObstaculo = temporizadorObstaculo;
        datos.temporizadorTilin = temporizadorTilin;

        // Datos del jugador
        datos.jugadorX = jugador.getX();
        datos.jugadorY = jugador.getY();
        datos.vidaActual = jugador.getSalud().getVidaActual();
        datos.vidaMaxima = jugador.getSalud().getVidaMaxima();
        datos.nivel = jugador.getGestorExperiencia().getNivelActual();
        datos.experiencia = jugador.getGestorExperiencia().getXpActual();
        datos.nivelesPendientes = jugador.getGestorExperiencia().getNivelesPendientes();
        datos.velocidadMovimiento = jugador.getVelocidadMovimiento();

        // Arsenal
        for (Arma arma : jugador.getArsenal()) {
            if (arma == null) continue;
            DatosArma da = new DatosArma();
            da.tipo = arma.getClass().getSimpleName();
            da.nivel = arma.getContadorMejoras();
            da.dano = arma.getDano();
            da.cooldown = arma.getCadenciaAtaque();
            datos.arsenal.add(da);
        }

        // Enemigos
        for (Enemigos enemigo : listaEnemigos) {
            if (enemigo == null || enemigo.estaMuerto()) continue;
            DatosEnemigo de = new DatosEnemigo();
            de.tipo = enemigo.getClass().getSimpleName();
            de.x = enemigo.getX();
            de.y = enemigo.getY();
            de.vida = enemigo.getVida();
            de.vidaMaxima = enemigo.getVidaMaxima();
            de.velocidad = enemigo.getVelocidad();
            de.mirandoDerecha = enemigo.isMirandoDerecha();
            datos.enemigos.add(de);
        }

        // Jefes
        for (Jefe jefe : listaJefes) {
            if (jefe == null || jefe.estaMuerto()) continue;
            DatosJefe dj = new DatosJefe();
            dj.x = jefe.getX();
            dj.y = jefe.getY();
            dj.velocidad = jefe.getVelocidad();
            dj.vida = jefe.getVida();
            dj.danoAtaque = jefe.getDanoAtaque();
            dj.atacando = jefe.isAtacando();
            dj.temporizadorAtaque = jefe.getTemporizadorAtaque();
            dj.tiempoEstado = jefe.getTiempoEstado();
            datos.jefes.add(dj);
        }

        // Obstáculos
        for (Obstaculos obs : listaObstaculos) {
            if (obs == null) continue;
            DatosObstaculo dobs = new DatosObstaculo();
            dobs.x = obs.getX();
            dobs.y = obs.getY();
            dobs.vida = obs.getVida();
            datos.obstaculos.add(dobs);
        }

        // Objetos en el suelo
        if (listaObjetosSuelo != null) {
            for (ObjetoSuelo obj : listaObjetosSuelo) {
                if (obj == null || obj.estaRecogido()) continue;
                DatosObjetoSuelo dobj = new DatosObjetoSuelo();
                dobj.tipo = obj.getTipo();
                dobj.x = obj.getX();
                dobj.y = obj.getY();
                dobj.valor = obj.getValor();
                dobj.variante = obj.getVariante();
                datos.objetosSuelo.add(dobj);
            }
        }

        Json json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        FileHandle archivo = Gdx.files.local(RUTA_GUARDADO);
        archivo.writeString(json.prettyPrint(datos), false);
    }

    public static DatosGuardado cargarDatos() {
        if (!existePartidaGuardada()) return null;
        Json json = new Json();
        return json.fromJson(DatosGuardado.class, Gdx.files.local(RUTA_GUARDADO));
    }

    public static void aplicarDatos(
            DatosGuardado datos,
            Personaje jugador,
            Array<Enemigos> listaEnemigos,
            Array<Jefe> listaJefes,
            Array<Obstaculos> listaObstaculos,
            Array<ObjetoSuelo> listaObjetosSuelo,
            TextureRegion[] framesZombieVerde,
            TextureRegion[] framesZombieRojo,
            TextureRegion[] framesEsqueleto,
            TextureRegion[] framesTilin,
            Array<TextureRegion> framesJefeCaminar,
            Array<TextureRegion> framesJefeAtaque,
            Texture texturaObstaculo,
            Texture texturaBotella,
            Texture texturaRifle,
            Texture texturaGema,
            Texture texturaCofre,
            Texture texturaCuchillo,
            Texture texturaBolaFuego,
            Texture texturaBola
    ) {
        if (datos == null) return;

        // Restaurar jugador
        jugador.setX(datos.jugadorX);
        jugador.setY(datos.jugadorY);
        jugador.getSalud().setVidaMaxima(datos.vidaMaxima);
        jugador.getSalud().setVidaActual(datos.vidaActual);
        jugador.getGestorExperiencia().setNivel(datos.nivel);
        jugador.getGestorExperiencia().setExperienciaActual(datos.experiencia);
        jugador.getGestorExperiencia().setNivelesPendientes(datos.nivelesPendientes);
        jugador.setVelocidadMovimiento(datos.velocidadMovimiento);

        // Restaurar arsenal
        Arma[] arsenal = jugador.getArsenal();
        for (int i = 0; i < arsenal.length; i++) {
            arsenal[i] = null;
        }
        int indiceSlot = 0;
        for (DatosArma da : datos.arsenal) {
            if (indiceSlot >= arsenal.length) break;
       
			Arma nuevaArma = crearArmaPorTipo(da.tipo, texturaBotella, texturaRifle,texturaCuchillo,texturaBolaFuego,texturaBola);
            if (nuevaArma != null) {
                int nivelGuardado = Math.max(1, da.nivel);
                for (int m = 1; m < nivelGuardado; m++) {
                    nuevaArma.aplicarMejoraProgresiva();
                }
                nuevaArma.setNivel(nivelGuardado);
                nuevaArma.setDano(da.dano);
                nuevaArma.setCooldown(da.cooldown);
                arsenal[indiceSlot++] = nuevaArma;
            }
        }

        // Restaurar enemigos
        listaEnemigos.clear();
        for (DatosEnemigo de : datos.enemigos) {
            Enemigos e = crearEnemigoPorTipo(
                    de.tipo, de.x, de.y,
                    framesZombieVerde, framesZombieRojo, framesEsqueleto, framesTilin
            );
            if (e != null) {
                e.setPosicionExacta(de.x, de.y);
                e.setVida(de.vida);
                e.setVidaMaxima(de.vidaMaxima);
                e.setVelocidad(de.velocidad);
                e.setMirandoDerecha(de.mirandoDerecha);
                listaEnemigos.add(e);
            }
        }

        // Restaurar jefes
        listaJefes.clear();
        for (DatosJefe dj : datos.jefes) {
            Jefe j = new Jefe(framesJefeCaminar, framesJefeAtaque, dj.x, dj.y);
            j.setEstadoGuardado(dj.x, dj.y, dj.vida, dj.velocidad, dj.danoAtaque, dj.atacando, dj.temporizadorAtaque, dj.tiempoEstado);
            listaJefes.add(j);
        }

        // Restaurar obstáculos
        listaObstaculos.clear();
        for (DatosObstaculo dobs : datos.obstaculos) {
            Obstaculos obs = new Obstaculos(dobs.x, dobs.y, texturaObstaculo, dobs.vida);
            listaObstaculos.add(obs);
        }

        // Restaurar objetos en el suelo
        if (listaObjetosSuelo != null) {
            listaObjetosSuelo.clear();
            for (DatosObjetoSuelo dobj : datos.objetosSuelo) {
                if (dobj == null) continue;
                ObjetoSuelo obj = crearObjetoSueloPorTipo(dobj);
                if (obj != null) {
                    obj.setPosicion(dobj.x, dobj.y);
                    listaObjetosSuelo.add(obj);
                }
            }
        }
    }

    private static Arma crearArmaPorTipo(String tipo, Texture texturaBotella, Texture texturaRifle,Texture texturaCuchillo,Texture texturaBolaFuego,Texture texturaBola) {
        switch (tipo) {
            case "Molotov":
                return new Molotov(texturaBotella);
            case "Fusil":
                return new Fusil(texturaRifle);
            case "ArmaCuchillo":
            	return new ArmaCuchillo(texturaCuchillo);
            case "ArmaLanzallamas":
            	return new ArmaLanzallamas(texturaBolaFuego);
            case "BolaPincho":
            	return new BolaPinchos(texturaBola);
            default:
                return null;
        }
    }

    private static Enemigos crearEnemigoPorTipo(
            String tipo, float x, float y,
            TextureRegion[] framesZombieVerde,
            TextureRegion[] framesZombieRojo,
            TextureRegion[] framesEsqueleto,
            TextureRegion[] framesTilin
    ) {
        switch (tipo) {
            case "ZombieVerde":
                return new ZombieVerde(framesZombieVerde, x, y);
            case "ZombieRojo":
                return new ZombieRojo(framesZombieRojo, x, y);
            case "Esqueleto":
                return new Esqueleto(framesEsqueleto, x, y);
            case "Tilin":
                return new Tilin(framesTilin, x, y);
            default:
                return null;
        }
    }

    private static ObjetoSuelo crearObjetoSueloPorTipo(DatosObjetoSuelo dobj) {
        if (dobj == null) return null;
        // Reconstruye GEMA_EXPERIENCIA (AZUL/VERDE/ROJA), CURACION (QUESO/POLLO), IMAN y COFRE_TESORO
        return new ObjetoSuelo(dobj.x, dobj.y, dobj.tipo, dobj.valor, dobj.variante);
    }
}