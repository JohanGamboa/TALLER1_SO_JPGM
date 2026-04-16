import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.List;

// ===== MODELO =====
class Proceso {
    String nombre;
    int llegada, rafaga, prioridad;
    int inicio, fin, espera, retorno;

    public Proceso(String n, int l, int r, int p) {
        nombre = n;
        llegada = l;
        rafaga = r;
        prioridad = p;
    }
}

// ===== MENU =====
class Menu extends JFrame {
    public Menu() {
        setTitle("ALGORITMOS DE PLANIFICACIÓN");
        setSize(400, 350);
        setLayout(new GridLayout(4,1,10,10));
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton fifo = crearBoton("FIFO", new Color(52,152,219));
        JButton sjf = crearBoton("SJF", new Color(46,204,113));
        JButton rr = crearBoton("Round Robin", new Color(241,196,15));
        JButton pr = crearBoton("Prioridad", new Color(231,76,60));

        add(fifo); add(sjf); add(rr); add(pr);

        fifo.addActionListener(e -> new Ventana("FIFO", this));
        sjf.addActionListener(e -> new Ventana("SJF", this));
        rr.addActionListener(e -> new Ventana("RR", this));
        pr.addActionListener(e -> new Ventana("PR", this));

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JButton crearBoton(String texto, Color color){
        JButton b = new JButton(texto);
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Arial", Font.BOLD, 16));
        return b;
    }
}

// ===== VENTANA =====
class Ventana extends JFrame {

    DefaultTableModel modelo;
    JPanel ganttPanel, tiemposPanel;
    JTextArea resultado;
    String algoritmo;
    JFrame menu;

    public Ventana(String algoritmo, JFrame menu) {
        this.algoritmo = algoritmo;
        this.menu = menu;

        setTitle("Algoritmo: " + algoritmo);
        setSize(1000, 650);
        setLayout(new BorderLayout(10,10));

        // TITULO
        JLabel titulo = new JLabel("ALGORITMO " + algoritmo, JLabel.CENTER);
        titulo.setFont(new Font("Arial", Font.BOLD, 22));
        add(titulo, BorderLayout.NORTH);

        // TABLA DINÁMICA
        if(algoritmo.equals("PR") || algoritmo.equals("RR")){
            modelo = new DefaultTableModel(
                    new String[]{"Proceso","Llegada","Ráfaga","Prioridad"},0);
        } else {
            modelo = new DefaultTableModel(
                    new String[]{"Proceso","Llegada","Ráfaga"},0);
        }

        JTable tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // BOTONES
        JPanel botones = new JPanel();

        JButton agregar = new JButton("Agregar");
        JButton calcular = new JButton("Calcular");
        JButton volver = new JButton("Volver");

        botones.add(agregar);
        botones.add(calcular);
        botones.add(volver);

        add(botones, BorderLayout.SOUTH);

        // PANEL DERECHO
        JPanel derecha = new JPanel(new BorderLayout());

        ganttPanel = new JPanel(new FlowLayout());
        tiemposPanel = new JPanel(new FlowLayout());

        resultado = new JTextArea(10,30);
        resultado.setEditable(false);

        derecha.add(ganttPanel, BorderLayout.NORTH);
        derecha.add(tiemposPanel, BorderLayout.CENTER);
        derecha.add(new JScrollPane(resultado), BorderLayout.SOUTH);

        add(derecha, BorderLayout.EAST);

        // EVENTOS
        agregar.addActionListener(e -> agregarFila());
        calcular.addActionListener(e -> calcular());
        volver.addActionListener(e -> {
            dispose();
            menu.setVisible(true);
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void agregarFila(){
        if(modelo.getColumnCount()==4){
            modelo.addRow(new Object[]{"P"+(modelo.getRowCount()+1),0,0,1});
        }else{
            modelo.addRow(new Object[]{"P"+(modelo.getRowCount()+1),0,0});
        }
    }

    // ===== CALCULO =====
    private void calcular(){
        List<Proceso> lista = new ArrayList<>();

        for(int i=0;i<modelo.getRowCount();i++){
            int prio = (modelo.getColumnCount()==4)
                    ? Integer.parseInt(modelo.getValueAt(i,3).toString()) : 0;

            lista.add(new Proceso(
                    modelo.getValueAt(i,0).toString(),
                    Integer.parseInt(modelo.getValueAt(i,1).toString()),
                    Integer.parseInt(modelo.getValueAt(i,2).toString()),
                    prio
            ));
        }

        if(algoritmo.equals("FIFO")){
            lista.sort(Comparator.comparingInt(p->p.llegada));
            calcularNormal(lista);
        }

        if(algoritmo.equals("SJF")){
            lista = sjf(lista);
        }

        if(algoritmo.equals("PR")){
            lista = prioridad(lista);
        }

        if(algoritmo.equals("RR")){
            lista = rr(lista,2);
        }

        mostrar(lista);
    }

    private void calcularNormal(List<Proceso> l){
        int t=0;
        for(Proceso p:l){
            if(t<p.llegada) t=p.llegada;
            p.inicio=t;
            p.fin=t+p.rafaga;
            p.retorno=p.fin-p.llegada;
            p.espera=p.retorno-p.rafaga;
            t=p.fin;
        }
    }

    // ===== SJF REAL =====
    private List<Proceso> sjf(List<Proceso> lista){
        List<Proceso> res=new ArrayList<>();
        int t=0;

        while(!lista.isEmpty()){
            List<Proceso> disp=new ArrayList<>();
            for(Proceso p:lista) if(p.llegada<=t) disp.add(p);

            if(disp.isEmpty()){ t++; continue; }

            disp.sort(Comparator.comparingInt(p->p.rafaga));
            Proceso p=disp.get(0);

            p.inicio=t;
            p.fin=t+p.rafaga;
            p.retorno=p.fin-p.llegada;
            p.espera=p.retorno-p.rafaga;

            t=p.fin;
            res.add(p);
            lista.remove(p);
        }
        return res;
    }

    // ===== PRIORIDAD REAL =====
    private List<Proceso> prioridad(List<Proceso> lista){
        List<Proceso> res=new ArrayList<>();
        int t=0;

        while(!lista.isEmpty()){
            List<Proceso> disp=new ArrayList<>();
            for(Proceso p:lista) if(p.llegada<=t) disp.add(p);

            if(disp.isEmpty()){ t++; continue; }

            disp.sort(Comparator.comparingInt(p->p.prioridad));
            Proceso p=disp.get(0);

            p.inicio=t;
            p.fin=t+p.rafaga;
            p.retorno=p.fin-p.llegada;
            p.espera=p.retorno-p.rafaga;

            t=p.fin;
            res.add(p);
            lista.remove(p);
        }
        return res;
    }

    // ===== ROUND ROBIN =====
    private List<Proceso> rr(List<Proceso> lista,int q){
        Queue<Proceso> cola=new LinkedList<>(lista);
        List<Proceso> res=new ArrayList<>();
        int t=0;

        while(!cola.isEmpty()){
            Proceso p=cola.poll();

            if(p.rafaga>q){
                t+=q;
                p.rafaga-=q;
                cola.add(p);
            }else{
                t+=p.rafaga;
                p.fin=t;
                p.retorno=p.fin-p.llegada;
                p.espera=p.retorno-p.rafaga;
                res.add(p);
            }
        }
        return res;
    }

    // ===== MOSTRAR =====
    private void mostrar(List<Proceso> l){
        ganttPanel.removeAll();
        tiemposPanel.removeAll();

        Color[] colores = {
                new Color(52,152,219),
                new Color(46,204,113),
                new Color(241,196,15),
                new Color(231,76,60)
        };

        int i=0;
        for(Proceso p:l){
            JLabel b=new JLabel(p.nombre, JLabel.CENTER);
            b.setOpaque(true);
            b.setBackground(colores[i%colores.length]);
            b.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            b.setPreferredSize(new Dimension(70,40));
            ganttPanel.add(b);
            i++;
        }

        for(Proceso p:l){
            JLabel t=new JLabel(String.valueOf(p.inicio));
            t.setPreferredSize(new Dimension(70,20));
            tiemposPanel.add(t);
        }

        tiemposPanel.add(new JLabel(String.valueOf(l.get(l.size()-1).fin)));

        double te=0,tr=0;

        StringBuilder esperaTxt = new StringBuilder();
        StringBuilder retornoTxt = new StringBuilder();

        StringBuilder sumEspera = new StringBuilder();
        StringBuilder sumRetorno = new StringBuilder();

        esperaTxt.append("TIEMPO DE ESPERA\n");
        retornoTxt.append("TIEMPO DE RETORNO\n");

        for(int j=0;j<l.size();j++){
            Proceso p = l.get(j);

            // ESPERA = inicio - llegada
            esperaTxt.append(p.nombre)
                    .append(" = (")
                    .append(p.inicio)
                    .append(" - ")
                    .append(p.llegada)
                    .append(") = ")
                    .append(p.espera)
                    .append("\n");

            // RETORNO = fin
            retornoTxt.append(p.nombre)
                    .append(" = ")
                    .append(p.retorno)
                    .append("\n");

            te += p.espera;
            tr += p.retorno;

            sumEspera.append(p.espera);
            sumRetorno.append(p.retorno);

            if(j < l.size()-1){
                sumEspera.append("+");
                sumRetorno.append("+");
            }
        }

        StringBuilder sb = new StringBuilder();

        sb.append(esperaTxt).append("\n");
        sb.append(retornoTxt).append("\n");

        sb.append("TIEMPO MEDIO DE ESPERA\n");
        sb.append("TEM = (")
                .append(sumEspera)
                .append(") / ")
                .append(l.size())
                .append(" = ")
                .append(te/l.size())
                .append("\n\n");

        sb.append("TIEMPO DE RETORNO MEDIO\n");
        sb.append("TRM = (")
                .append(sumRetorno)
                .append(") / ")
                .append(l.size())
                .append(" = ")
                .append(tr/l.size());

        resultado.setText(sb.toString());

        ganttPanel.revalidate();
        tiemposPanel.revalidate();
    }
}

// ===== MAIN =====
public class Main {
    public static void main(String[] args) {
        new Menu();
    }
}