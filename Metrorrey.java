
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;

public class Metrorrey {

    int contador = 0;
    LocalTime hActual;
    int eActual;
    int eInicial;
    int eFinal;
    boolean lluvia;

    public static final int[][] tabla_distancias = new int[38][38];

    /*La idea es meter el num de cada estación como clave y en el array de ints meter los datos, y luego en la tabla 
    representar que estaciones están conectadas y distancia entre ellas 
    Valores en int[] = {linea de la parada, }*/
    public HashMap<Integer, int[]> datos = new HashMap<>();

    public ArrayList<Integer> res = new ArrayList<>();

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
    int CUAUHTEMOC = 11;
    int DEL_GOLFO = 12;
    int FELIX_U_GOMEZ = 13;
    int PARQUE_FUNDIDORA = 14;
    int Y_GRIEGA = 15;
    int ELOY_CAVAZOS = 16;
    int LERDO_DE_TEJEDA = 17;
    int EXPOSICION = 18;
    int SENDERO = 19;
    int ANTIAGO_TAPIA = 20;
    int SAN_NICOLAS = 21;
    int ANAHUAC = 22;
    int UNIVERSIDAD = 23;
    int NINOS_HEROES = 24;
    int REGINA = 25;
    int GRAL_ANAYA = 26;
    int ALAMEDA = 27;
    int FUNDADORES = 28;
    int PADRE_MIER = 29;
    int GRAL_I_ZARAGOZA = 30;
    int SANTA_LUCIA = 31;
    int COL_OBRERA = 32;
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

        //Declarar valores en tablas
        datos.put(TALLERES, new int[]{1, 2, 3});
    }

    static class Contexto {

        boolean lluvia;
        LocalTime hora;
        double wTiempo = 1.0;
        double hayLluvia = 1.5;

    }

    public int heuristica(int estacion, int linea, boolean trasbordo) {
        return 1;
    }

    public int hora(int linea, LocalTime h) {
        return 2;
    }

    public void A_estrella() {

    }

}
