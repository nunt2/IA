import java.io.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Interfaz_Metrorrey extends JFrame {
    static final String[] Paradas = {
        "Talleres", "San Bernabé", "Unidad Modelo", "Aztlán", "Penitenciaría",
        "Alfonso Reyes", "Mitras", "Simón Bolívar", "Hospital", "Edison",
        "Central", "Cuauhtémoc", "Del Golfo", "Félix U. Gómez", "Parque Fundidora",
        "Y Griega", "Eloy Cavazos", "Lerdo de Tejeda", "Exposición", "Sendero",
        "Santiago Tapia", "San Nicolás", "Anáhuac", "Universidad", "Niños Héroes",
        "Regina", "General Anaya", "Alameda", "Fundadores", "Padre Mier",
        "Gral. I. Zaragoza", "Santa Lucía", "Colonia Obrera", "Metalúrgicos", "Colonia Moderna",
        "Ruiz Cortines", "Los Ángeles", "Hospital Metropolitano"
    };
    
    private static JLabel directionsLabel = new JLabel("¿En qué Línea usas el metro?");
    private static JLabel outputLabel = new JLabel();
    private static JTextField nameBox = new JTextField(25);
    private static JButton nameButton = new JButton("Calcular Ruta");
    public static void main(String[] args) throws Exception{
        Interfaz_Metrorrey window = new Interfaz_Metrorrey();
        window.setSize(1280,1080);
        window.setVisible(true);
        window.setTitle("Interfaz Metrorrey");

        window.setLayout(new FlowLayout());
        window.getContentPane().add(directionsLabel);
        window.getContentPane().add(nameBox);
        window.getContentPane().add(nameButton);
        window.getContentPane().add(outputLabel);
        //Elementos Swing
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    }
        
}
