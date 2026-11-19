import java.time.LocalTime;
import java.util.*;

public class Metrorrey {
  static class Contexto {
        boolean lluvia;
        LocalTime hora;
        double wTiempo = 1.0;          
        double transbordo = 3.0; 
        double hayLluvia = 1.5;     
        static final double VMAX = 70.0;
}
