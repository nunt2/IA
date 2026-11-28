
import static java.lang.Thread.sleep;
import java.time.LocalTime;
import java.util.*;

public class Metrorrey {

    int contador = 0;
    LocalTime hActual;
    int eInicial;
    int eFinal;
    boolean lluvia;
    double tiempoTotal = 0;

    LocalTime apertura = LocalTime.of(5, 0);
    LocalTime madrugada = LocalTime.of(6, 0);
    LocalTime mañana = LocalTime.of(9, 30);
    LocalTime tarde = LocalTime.of(17, 0);
    LocalTime noche = LocalTime.of(21, 0);
    LocalTime noche_2 = LocalTime.of(22, 30);
    LocalTime cierre = LocalTime.of(0, 0);

    public static final double[][] tabla_tiempos = new double[41][41];

    /*La idea es meter el num de cada estación como clave y en el array de ints meter los datos, y luego en la tabla 
    representar que estaciones están conectadas y distancia entre ellas 
    Valores en double[] = {linea de la parada, si afecta lluvia o no (si es subterranea) 1 = si afecta 0 = no afecta,
    coordenadas geográficas para calcular distancia entre estaciones, las usa el metodo distancia}*/
    public HashMap<Integer, double[]> datos = new HashMap<>();

    static final int TALLERES = 0;
    static final int SAN_BERNABE = 1;
    static final int UNIDAD_MODELO = 2;
    static final int AZTLAN = 3;
    static final int PENITENCIARIA = 4;
    static final int ALFONSO_REYES = 5;
    static final int MITRAS = 6;
    static final int SIMON_BOLIVAR = 7;
    static final int HOSPITAL = 8;
    static final int EDISON = 9;
    static final int CENTRAL = 10;
    static final int CUAUHTEMOC_1 = 11;
    static final int DEL_GOLFO = 12;
    static final int FELIX_U_GOMEZ_1 = 13;
    static final int PARQUE_FUNDIDORA = 14;
    static final int Y_GRIEGA = 15;
    static final int ELOY_CAVAZOS = 16;
    static final int LERDO_DE_TEJEDA = 17;
    static final int EXPOSICION = 18;
    static final int SENDERO = 19;
    static final int SANTIAGO_TAPIA = 20;
    static final int SAN_NICOLAS = 21;
    static final int ANAHUAC = 22;
    static final int UNIVERSIDAD = 23;
    static final int NINOS_HEROES = 24;
    static final int REGINA = 25;
    static final int GRAL_ANAYA = 26;
    static final int CUAUHTEMOC_2 = 38;
    static final int ALAMEDA = 27;
    static final int FUNDADORES = 28;
    static final int PADRE_MIER = 29;
    static final int GRAL_I_ZARAGOZA_2 = 30;
    static final int GRAL_I_ZARAGOZA_3 = 39;
    static final int SANTA_LUCIA = 31;
    static final int COL_OBRERA = 32;
    static final int FELIX_U_GOMEZ_3 = 40;
    static final int METALURGICOS = 33;
    static final int COL_MODERNA = 34;
    static final int RUIZ_CORTINES = 35;
    static final int LOS_ANGELES = 36;
    static final int HOSPITAL_METROPOLITANO = 37;

    static final int CUAUHTEMOC = 41;
    static final int GRAL_I_ZARAGOZA = 43;
    static final int FELIX_U_GOMEZ = 42;

    public Metrorrey(int estacionInicial, int estacionFinal, LocalTime hora, boolean hayLluvia) {
        eInicial = estacionInicial;
        eFinal = estacionFinal;
        hActual = hora;
        lluvia = hayLluvia;

        //Declarar valores en datos
        //Línea 1
        datos.put(TALLERES, new double[]{1.0, 1.0, 25.7592225, -100.3684444});
        datos.put(SAN_BERNABE, new double[]{1.0, 1.0, 25.7484133, -100.3616769});
        datos.put(UNIDAD_MODELO, new double[]{1.0, 1.0, 25.7418917, -100.3549436});
        datos.put(AZTLAN, new double[]{1.0, 1.0, 25.7320912, -100.3472248});
        datos.put(PENITENCIARIA, new double[]{1.0, 1.0, 25.7232808, -100.3425338});
        datos.put(ALFONSO_REYES, new double[]{1.0, 1.0, 25.7157763, -100.3424743});
        datos.put(MITRAS, new double[]{1.0, 1.0, 25.7058311, -100.3423898});
        datos.put(SIMON_BOLIVAR, new double[]{1.0, 1.0, 25.6987491, -100.3431812});
        datos.put(HOSPITAL, new double[]{1.0, 1.0, 25.6919305, -100.3440963});
        datos.put(EDISON, new double[]{1.0, 1.0, 25.6869288, -100.3334516});
        datos.put(CENTRAL, new double[]{1.0, 1.0, 25.6869903, -100.3242354});
        datos.put(CUAUHTEMOC_1, new double[]{1.0, 1.0, 25.6861981, -100.3173583});
        datos.put(DEL_GOLFO, new double[]{1.0, 1.0, 25.6850601, -100.3065706});
        datos.put(FELIX_U_GOMEZ_1, new double[]{1.0, 1.0, 25.6839908, -100.2968587});
        datos.put(PARQUE_FUNDIDORA, new double[]{1.0, 1.0, 25.6837352, -100.2881288});
        datos.put(Y_GRIEGA, new double[]{1.0, 1.0, 25.6832849, -100.2794542});
        datos.put(ELOY_CAVAZOS, new double[]{1.0, 1.0, 25.6800659, -100.2641447});
        datos.put(LERDO_DE_TEJEDA, new double[]{1.0, 1.0, 25.6798100, -100.2522430});
        datos.put(EXPOSICION, new double[]{1.0, 1.0, 25.6795144, -100.2454328});

        //Línea 2
        datos.put(SENDERO, new double[]{2.0, 1.0, 25.7688063, -100.2928666});
        datos.put(SANTIAGO_TAPIA, new double[]{2.0, 1.0, 25.7593652, -100.2956475});
        datos.put(SAN_NICOLAS, new double[]{2.0, 1.0, 25.7526724, -100.2980396});
        datos.put(ANAHUAC, new double[]{2.0, 1.0, 25.7398493, -100.3026342});
        datos.put(UNIVERSIDAD, new double[]{2.0, 1.0, 25.7243785, -100.3082101});
        datos.put(NINOS_HEROES, new double[]{2.0, 1.0, 25.7170416, -100.3108051});
        datos.put(REGINA, new double[]{2.0, 0, 25.7080838, -100.3140539});
        datos.put(GRAL_ANAYA, new double[]{2.0, 0, 25.6963762, -100.3168927});
        datos.put(CUAUHTEMOC_2, new double[]{2.0, 0, 25.6863465, -100.3169009});
        datos.put(ALAMEDA, new double[]{2.0, 0, 25.6769996, -100.3181672});
        datos.put(FUNDADORES, new double[]{2.0, 0, 25.6722768, -100.3187897});
        datos.put(PADRE_MIER, new double[]{2.0, 0, 25.6686077, -100.3155673});
        datos.put(GRAL_I_ZARAGOZA_2, new double[]{2.0, 0, 25.6677490, -100.3102087});

        //Línea 3
        datos.put(GRAL_I_ZARAGOZA_3, new double[]{3.0, 0, 25.6677490, -100.3102087});
        datos.put(SANTA_LUCIA, new double[]{3.0, 1.0, 25.6715040, -100.2985066});
        datos.put(COL_OBRERA, new double[]{3.0, 1.0, 25.6783525, -100.2976026});
        datos.put(FELIX_U_GOMEZ_3, new double[]{3.0, 1.0, 25.6839271, -100.2968293});
        datos.put(METALURGICOS, new double[]{3.0, 1.0, 25.6899605, -100.2959802});
        datos.put(COL_MODERNA, new double[]{3.0, 1.0, 25.7003325, -100.2927707});
        datos.put(RUIZ_CORTINES, new double[]{3.0, 1.0, 25.7032854, -100.2885553});
        datos.put(LOS_ANGELES, new double[]{3.0, 1.0, 25.7071884, -100.2830408});
        datos.put(HOSPITAL_METROPOLITANO, new double[]{3.0, 1.0, 25.7139752, -100.2732251});

        datos.put(CUAUHTEMOC, new double[]{.0, 1.0, 25.6861981, -100.3173583});
        datos.put(GRAL_I_ZARAGOZA, new double[]{.0, 1.0, 25.6677490, -100.3102087});
        datos.put(FELIX_U_GOMEZ, new double[]{.0, 1.0, 25.6839271, -100.2968293});

        //Rellenamos la tabla de tiempo y relaciones
        //Línea 1
        tabla_tiempos[TALLERES][SAN_BERNABE] = 2;
        tabla_tiempos[SAN_BERNABE][UNIDAD_MODELO] = 2;
        tabla_tiempos[UNIDAD_MODELO][AZTLAN] = 3;
        tabla_tiempos[AZTLAN][PENITENCIARIA] = 2;
        tabla_tiempos[PENITENCIARIA][ALFONSO_REYES] = 2;
        tabla_tiempos[ALFONSO_REYES][MITRAS] = 2;
        tabla_tiempos[MITRAS][SIMON_BOLIVAR] = 1;
        tabla_tiempos[SIMON_BOLIVAR][HOSPITAL] = 2;
        tabla_tiempos[HOSPITAL][EDISON] = 2;
        tabla_tiempos[EDISON][CENTRAL] = 2;
        tabla_tiempos[CENTRAL][CUAUHTEMOC_1] = 2;
        tabla_tiempos[CUAUHTEMOC_1][DEL_GOLFO] = 2;
        tabla_tiempos[CUAUHTEMOC_1][CUAUHTEMOC_2] = 1;
        tabla_tiempos[DEL_GOLFO][FELIX_U_GOMEZ_1] = 1;
        tabla_tiempos[FELIX_U_GOMEZ_1][FELIX_U_GOMEZ_3] = 1;
        tabla_tiempos[FELIX_U_GOMEZ_1][PARQUE_FUNDIDORA] = 2;
        tabla_tiempos[PARQUE_FUNDIDORA][Y_GRIEGA] = 2;
        tabla_tiempos[Y_GRIEGA][ELOY_CAVAZOS] = 3;
        tabla_tiempos[ELOY_CAVAZOS][LERDO_DE_TEJEDA] = 2;
        tabla_tiempos[LERDO_DE_TEJEDA][EXPOSICION] = 2;

        //Línea 2
        tabla_tiempos[SENDERO][SANTIAGO_TAPIA] = 2;
        tabla_tiempos[SANTIAGO_TAPIA][SAN_NICOLAS] = 1;
        tabla_tiempos[SAN_NICOLAS][ANAHUAC] = 3;
        tabla_tiempos[ANAHUAC][UNIVERSIDAD] = 3;
        tabla_tiempos[UNIVERSIDAD][NINOS_HEROES] = 2;
        tabla_tiempos[NINOS_HEROES][REGINA] = 2;
        tabla_tiempos[REGINA][GRAL_ANAYA] = 2;
        tabla_tiempos[GRAL_ANAYA][CUAUHTEMOC_2] = 3;
        tabla_tiempos[CUAUHTEMOC_2][ALAMEDA] = 2;
        tabla_tiempos[ALAMEDA][FUNDADORES] = 1;
        tabla_tiempos[FUNDADORES][PADRE_MIER] = 1;
        tabla_tiempos[PADRE_MIER][GRAL_I_ZARAGOZA_2] = 1;
        tabla_tiempos[GRAL_I_ZARAGOZA_2][GRAL_I_ZARAGOZA_3] = 1;

        //Línea 3
        tabla_tiempos[GRAL_I_ZARAGOZA_3][SANTA_LUCIA] = 2;
        tabla_tiempos[SANTA_LUCIA][COL_OBRERA] = 2;
        tabla_tiempos[COL_OBRERA][FELIX_U_GOMEZ_3] = 1;
        tabla_tiempos[FELIX_U_GOMEZ_3][METALURGICOS] = 2;
        tabla_tiempos[METALURGICOS][COL_MODERNA] = 2;
        tabla_tiempos[COL_MODERNA][RUIZ_CORTINES] = 1;
        tabla_tiempos[RUIZ_CORTINES][LOS_ANGELES] = 3;
        tabla_tiempos[LOS_ANGELES][HOSPITAL_METROPOLITANO] = 1;

        for (int i = 0; i < 41; i++) {
            for (int j = 0; j < 41; j++) {
                if (tabla_tiempos[i][j] > 0) {
                    tabla_tiempos[j][i] = tabla_tiempos[i][j];
                }
            }
        }
    }

    public void trasbordo_inicio() {
        switch (eInicial) {
            case 41:
                if (eFinal == 42) {
                    eInicial = 11;
                    break;
                } else if (eFinal == 43) {
                    eInicial = 38;
                    break;
                } else if (datos.get(eFinal)[0] != 2) {
                    eInicial = 11;
                    break;
                } else {
                    eInicial = 38;
                    break;
                }
            case 42:
                if (eFinal == 41) {
                    eInicial = 13;
                    break;
                } else if (eFinal == 43) {
                    eInicial = 40;
                    break;
                } else if (datos.get(eFinal)[0] != 3) {
                    eInicial = 13;
                    break;
                } else {
                    eInicial = 40;
                    break;
                }
            case 43:
                if (eFinal == 41) {
                    eInicial = 30;
                    break;
                } else if (eFinal == 42) {
                    eInicial = 39;
                    break;
                } else if (datos.get(eFinal)[0] != 2) {
                    eInicial = 30;
                    break;
                } else {
                    eInicial = 39;
                    break;
                }
        }
    }

    public void trasbordo_fin() {
        switch (eFinal) {
            case 41:
                if (eInicial == 42) {
                    eFinal = 11;
                    break;
                } else if (eInicial == 43) {
                    eFinal = 38;
                    break;
                } else if (datos.get(eInicial)[0] == 1) {
                    eFinal = 11;
                    break;
                } else {
                    eFinal = 38;
                    break;
                }
            case 42:
                if (eInicial == 41) {
                    eFinal = 13;
                    break;
                } else if (eInicial == 43) {
                    eFinal = 40;
                    break;
                } else if (datos.get(eInicial)[0] == 1) {
                    eFinal = 13;
                    break;
                } else {
                    eFinal = 40;
                    break;
                }
            case 43:
                if (eInicial == 41) {
                    eFinal = 30;
                    break;
                } else if (eInicial == 42) {
                    eFinal = 39;
                    break;
                } else if (datos.get(eInicial)[0] == 2) {
                    eFinal = 30;
                    break;
                } else {
                    eFinal = 39;
                    break;
                }
        }
    }

    public double peso(int estacionBase, int estacionDestino) {
        double res;
        res = 100 * tabla_tiempos[estacionBase][estacionDestino];
        //Si llueve y no son las dos estaciones subterraneas, le mete el debuffo de lluvia 
        if (lluvia && !(datos.get(estacionBase)[1] == 0 && datos.get(estacionDestino)[1] == 0)) {
            res = res * 1.5;
        }

        //Si las líneas de las estaciones son diferentes, suma el peso del tiempo de espera de la línea a coger
        if (datos.get(estacionBase)[0] != datos.get(estacionDestino)[0]) {
            res = res + 100 * hora(datos.get(estacionDestino)[0], hActual);
        }

        return res;
    }

    public double hora(double linea, LocalTime h) {
        if ((linea == 3) || (h.compareTo(apertura) > 0 && h.compareTo(madrugada) < 0) || h.compareTo(noche_2) > 0 || h.equals(cierre)) {
            return 7.5;
        } else {
            if ((h.compareTo(madrugada) >= 0 && h.compareTo(mañana) < 0) || (h.compareTo(tarde) >= 0 && (h.compareTo(noche) < 0))) {
                return 2.5;
            } else {
                return 5;
            }
        }
    }

    //Esta función para calcular la distancia la he sacado de https://www.baeldung.com/java-find-distance-between-points, y  modificado nombres
    double heuristica(int estacion) {
        double Radio = 6371;

        double lat1Rad = Math.toRadians(datos.get(estacion)[2]);
        double lat2Rad = Math.toRadians(datos.get(eFinal)[2]);
        double lon1Rad = Math.toRadians(datos.get(estacion)[3]);
        double lon2Rad = Math.toRadians(datos.get(eFinal)[3]);

        double x = (lon2Rad - lon1Rad) * Math.cos((lat1Rad + lat2Rad) / 2);
        double y = (lat2Rad - lat1Rad);
        double dist = Math.sqrt(x * x + y * y) * Radio;

        return dist * 80;
    }

    public ArrayList<Integer> A_estrella() throws InterruptedException {
        if (eInicial == eFinal) {
            System.out.println("El origen y el destino son los mismos");
            return null;
        }
        double[] D = new double[41];
        Arrays.fill(D, Double.MAX_VALUE);
        D[eInicial] = 0;
        int[] P = new int[41];
        Arrays.fill(P, -2);
        P[eInicial] = -1;
        boolean[] abiertos = new boolean[41];
        Arrays.fill(abiertos, false);
        abiertos[eInicial] = true;
        boolean[] cerrados = new boolean[41];
        Arrays.fill(cerrados, false);
        boolean llegado = false;
        int v = 0;
        while (!llegado) {
            v = -1;
            double cont = Double.MAX_VALUE - 1;
            for (int i = 0; i < D.length; i++) {
                if ((abiertos[i] == true) && D[i] + heuristica(i) < cont) {
                    cont = D[i] + heuristica(i);
                    v = i;
                }
            }
            sleep(10);
            cerrados[v] = true;
            abiertos[v] = false;
            if (v == eFinal) {
                llegado = true;
            } else {
                System.out.println(v);
                for (int i = 0; i < 41; i++) {
                    if (tabla_tiempos[v][i] > 0 && cerrados[i] == false) {

                        double peso_vecino = D[v] + peso(v, i);
                        if (D[i] > peso_vecino) {
                            D[i] = peso_vecino;
                            P[i] = v;
                            abiertos[i] = true;
                            System.out.println(" vertice: " + i + " g: " + D[i]);
                        }
                    }
                }
            }

        }
        tiempoTotal = D[eFinal] / 100 + hora(datos.get(eInicial)[0], hActual);
        ArrayList<Integer> res = new ArrayList<>();
        boolean sigue = true;
        while (sigue) {
            res.addFirst(v);
            v = P[v];
            if (v == -1) {
                sigue = false;
            }
        }
        return res;
    }

    public static void main(String[] args) throws InterruptedException {
        LocalTime date = LocalTime.of(12, 0);
        Metrorrey prueba = new Metrorrey(CUAUHTEMOC, METALURGICOS, date, true);
        prueba.trasbordo_inicio();
        prueba.trasbordo_fin();
        ArrayList<Integer> camino = prueba.A_estrella();
        if (camino != null) {
            Iterator<Integer> it = camino.iterator();
            int estacion;
            System.out.println("Lista de estaciones en orden: ");
            while (it.hasNext()) {
                estacion = it.next();
                System.out.println("" + estacion + "");
            }
            System.out.println("Tiempo total: " + prueba.tiempoTotal + " min");
        }
    }

}
