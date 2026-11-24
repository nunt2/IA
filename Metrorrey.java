
import java.time.LocalTime;
import java.util.HashMap;

public class Metrorrey {

    int contador = 0;
    LocalTime hActual;
    int eActual;
    int eInicial;
    int eFinal;
    boolean lluvia;

    LocalTime apertura = LocalTime.of(5, 0);
    LocalTime madrugada = LocalTime.of(6, 0);
    LocalTime mañana = LocalTime.of(9, 30);
    LocalTime tarde = LocalTime.of(17, 0);
    LocalTime noche = LocalTime.of(21, 0);
    LocalTime noche_2 = LocalTime.of(22, 30);
    LocalTime cierre = LocalTime.of(0, 0);

    public static final double[][] tabla_tiempos = new double[40][40];

    /*La idea es meter el num de cada estación como clave y en el array de ints meter los datos, y luego en la tabla 
    representar que estaciones están conectadas y distancia entre ellas 
    Valores en int[] = {linea de la parada, si afecta lluvia o no (si es subterranea) 1 = si afecta 0 = no afecta}*/
    public HashMap<Integer, int[]> datos = new HashMap<>();

    int TALLERES = 0;
    int SAN_BERNABE = 1;
    int UNIDAD_MODELO = 2;
    int AZTLAN = 3;
    int PENITENCIARIA = 4;
    int ALFONSO_REYES = 5;
    int MITRAS = 6;
    int SIMON_BOLIVAR = 7;
    int HOSPITAL = 8;
    int EDISON = 9;
    int CENTRAL = 10;
    int CUAUHTEMOC_1 = 11;
    int DEL_GOLFO = 12;
    int FELIX_U_GOMEZ_1 = 13;
    int PARQUE_FUNDIDORA = 14;
    int Y_GRIEGA = 15;
    int ELOY_CAVAZOS = 16;
    int LERDO_DE_TEJEDA = 17;
    int EXPOSICION = 18;
    int SENDERO = 19;
    int SANTIAGO_TAPIA = 20;
    int SAN_NICOLAS = 21;
    int ANAHUAC = 22;
    int UNIVERSIDAD = 23;
    int NINOS_HEROES = 24;
    int REGINA = 25;
    int GRAL_ANAYA = 26;
    int CUAUHTEMOC_2 = 38;
    int ALAMEDA = 27;
    int FUNDADORES = 28;
    int PADRE_MIER = 29;
    int GRAL_I_ZARAGOZA_2 = 30;
    int GRAL_I_ZARAGOZA_3 = 39;
    int SANTA_LUCIA = 31;
    int COL_OBRERA = 32;
    int FELIX_U_GOMEZ_3 = 40;
    int METALURGICOS = 33;
    int COL_MODERNA = 34;
    int RUIZ_CORTINES = 35;
    int LOS_ANGELES = 36;
    int HOSPITAL_METROPOLITANO = 37;

    public Metrorrey(int estacionInicial, int estacionFinal, LocalTime hora, boolean hayLluvia) {
        eInicial = estacionInicial;
        eFinal = estacionFinal;
        hActual = hora;
        lluvia = hayLluvia;

        //Declarar valores en datos
        //Línea 1
        datos.put(TALLERES, new int[]{1, 1});
        datos.put(SAN_BERNABE, new int[]{1, 1});
        datos.put(UNIDAD_MODELO, new int[]{1, 1});
        datos.put(AZTLAN, new int[]{1, 1});
        datos.put(PENITENCIARIA, new int[]{1, 1});
        datos.put(ALFONSO_REYES, new int[]{1, 1});
        datos.put(MITRAS, new int[]{1, 1});
        datos.put(SIMON_BOLIVAR, new int[]{1, 1});
        datos.put(HOSPITAL, new int[]{1, 1});
        datos.put(EDISON, new int[]{1, 1});
        datos.put(CENTRAL, new int[]{1, 1});
        datos.put(CUAUHTEMOC_1, new int[]{1, 1});
        datos.put(DEL_GOLFO, new int[]{1, 1});
        datos.put(FELIX_U_GOMEZ_1, new int[]{1, 1});
        datos.put(PARQUE_FUNDIDORA, new int[]{1, 1});
        datos.put(Y_GRIEGA, new int[]{1, 1});
        datos.put(ELOY_CAVAZOS, new int[]{1, 1});
        datos.put(LERDO_DE_TEJEDA, new int[]{1, 1});
        datos.put(EXPOSICION, new int[]{1, 1});

        //Línea 2
        datos.put(SENDERO, new int[]{2, 1});
        datos.put(SANTIAGO_TAPIA, new int[]{2, 1});
        datos.put(SAN_NICOLAS, new int[]{2, 1});
        datos.put(ANAHUAC, new int[]{2, 1});
        datos.put(UNIVERSIDAD, new int[]{2, 1});
        datos.put(NINOS_HEROES, new int[]{2, 1});
        datos.put(REGINA, new int[]{2, 0});
        datos.put(GRAL_ANAYA, new int[]{2, 0});
        datos.put(CUAUHTEMOC_2, new int[]{2, 0});
        datos.put(ALAMEDA, new int[]{2, 0});
        datos.put(FUNDADORES, new int[]{2, 0});
        datos.put(PADRE_MIER, new int[]{2, 0});
        datos.put(GRAL_I_ZARAGOZA_2, new int[]{2, 0});

        //Línea 3
        datos.put(GRAL_I_ZARAGOZA_3, new int[]{3, 0});
        datos.put(SANTA_LUCIA, new int[]{3, 1});
        datos.put(COL_OBRERA, new int[]{3, 1});
        datos.put(FELIX_U_GOMEZ_3, new int[]{3, 1});
        datos.put(METALURGICOS, new int[]{3, 1});
        datos.put(COL_MODERNA, new int[]{3, 1});
        datos.put(RUIZ_CORTINES, new int[]{3, 1});
        datos.put(LOS_ANGELES, new int[]{3, 1});
        datos.put(HOSPITAL_METROPOLITANO, new int[]{3, 1});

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

        for (int i = 0; i < 40; i++) {
            for (int j = 0; j < 40; j++) {
                if (tabla_tiempos[i][j] > 0) {
                    tabla_tiempos[j][i] = tabla_tiempos[i][j];
                }
            }
        }
    }

    public double heuristica(int estacionBase, int estacionDestino) {
        double res;
        res = 100 * tabla_tiempos[estacionBase][estacionDestino];
        //Si llueve y no son las dos estaciones subterraneas, le mete el debuffo de lluvia 
        if (lluvia && !(datos.get(estacionBase)[1] == 0 && datos.get(estacionDestino)[1] == 0)) {
            res = res * 1.5;
        }

        //Si las líneas de las estaciones son diferentes, suma el peso del tiempo de espera de la línea a coger
        if (datos.get(estacionBase)[0] != datos.get(estacionDestino)[0]) {
            res = res + 100 * hora(estacionDestino, hActual);
        }

        return res;
    }

    public double hora(int linea, LocalTime h) {
        if ((linea == 3) || (h.compareTo(apertura) > 0 && h.compareTo(madrugada) < 0) || (h.compareTo(noche_2) > 0 && (h.compareTo(cierre) < 0))) {
            return 15;
        } else {
            if ((h.compareTo(madrugada) > 0 && h.compareTo(mañana) < 0) || (h.compareTo(tarde) > 0 && (h.compareTo(noche) < 0))) {
                return 4;
            } else {
                return 12.5;
            }
        }
    }

    public void A_estrella() {

    }

}
