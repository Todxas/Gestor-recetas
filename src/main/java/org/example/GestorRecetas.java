package org.example;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerConfigurationException;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

public class GestorRecetas {
    static File docDAT =new File("src/main/java/org/example/Documentos/recetas.dat");
    static File docXML =new File("src/main/java/org/example/Documentos/recetas.xml");
    static File docJSON =new File("src/main/java/org/example/Documentos/configuracion.json");
    static Scanner sc=new Scanner(System.in);
    static Configuracion configuracion = new Configuracion();
    public static void main(String[] args) throws IOException {
       if(!docDAT.exists()){
           try{
               docDAT.createNewFile();}
           catch(Exception e){
               throw new RuntimeException(e);
           }
       }
        boolean salida=false;
        int opcion=0;
        comprobar();
        historial();
        while (salida==false){
            Contar();
            System.out.println("1. Mostrar recetas");
            System.out.println("2. Buscar receta");
            System.out.println("3. Cambiar tiempo de receta");
            System.out.println("4. Añadir nueva receta");
            System.out.println("5. Exportar a xml");
            System.out.println("6. Salir");
            opcion=sc.nextInt();
            if(opcion==1){
                configuracion.setSeleccion("Mostrar recetas");
                mostrar();
            }
            if(opcion==2){
                configuracion.setSeleccion("Buscar receta");
                Buscar();
            }
            if(opcion==3){
                configuracion.setSeleccion("Modificar tiempo de receta");
                modificarTiempo();
            }
            if(opcion==4){
                configuracion.setSeleccion("Añadir nueva receta");
                Añadir();
            }
            if(opcion==5){
                configuracion.setSeleccion("Exportar a xml");
                Exportar();
            }
            if(opcion==6){
                salida=true;
                metergson();
            }
        }
    }

    private static void comprobar() throws IOException {
        if (!docDAT.exists()){
            docDAT.createNewFile();
        }
        if (docDAT.length()==0){
            try(DataOutputStream escribeFichero = new DataOutputStream( new FileOutputStream(docDAT,true))){
                String[] Comidas = {"Espaguetis", "Albondigas", "Hamburguesa"};
                int[] ids={1,2,3};
                int [] tiempo={45,10,15};
                try (RandomAccessFile fichero = new RandomAccessFile(docDAT, "rw")) {
                    for (int i = 0; i < Comidas.length; i++) {
                        StringBuffer nombre = new StringBuffer(Comidas[i]);
                        nombre.setLength(30);
                        escribeFichero.writeChars(nombre.toString());
                        escribeFichero.writeInt(ids[i]);
                        escribeFichero.writeInt(tiempo[i]);
                    }
                    System.out.println("Registros almacenados correctamente.");
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private static void historial() {
        if (!docJSON.exists() || docJSON.length() == 0) {
            return;
        }
        Gson gson = new Gson();
        try (FileReader historial = new FileReader(docJSON)) {
            Configuracion[] historia = gson.fromJson(historial, Configuracion[].class);
            if (historia != null) {
                for (Configuracion i : historia) {
                    System.out.println(i);
                    System.out.println();
                }
            }
        } catch (Exception e) {
            System.out.println("Aviso: El formato del historial anterior era diferente o estaba vacío.");
        }
    }

    private static void Contar(){
        char[] nombre=new char[30];
        int contador=0;
        try(RandomAccessFile contar=new RandomAccessFile(docDAT,"r")) {
            while(contar.getFilePointer()< docDAT.length()){
                for (int i=0;i<nombre.length;i++){
                    nombre[i] = contar.readChar();
                }
                int id=(contar.readInt());
                int tiempo2=contar.readInt();
                contador++;
            }
            configuracion.setNrecetas(contador);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void mostrar(){
        try(RandomAccessFile mostrar=new RandomAccessFile(docDAT,"r")) {
            while(mostrar.getFilePointer()< docDAT.length()){
                char[] nombre=new char[30];
                for (int i=0;i<nombre.length;i++){
                    nombre[i] = mostrar.readChar();
                }
                String nombreaparece=new String(nombre).trim();
                Receta receta = new Receta(nombreaparece,mostrar.readInt(),mostrar.readInt());
                System.out.println("ID: "+receta.getId());
                System.out.println("Nombre: "+receta.getNombre());
                System.out.println("Tiempo de preparacíon: "+receta.getTiempo());
                System.out.println("-----------------------------------");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static void Buscar() {
        System.out.println("Ingrese el id de la receta que deseas ver");
        int id=sc.nextInt();
        boolean encontrado=false;
        int ids=0;
        int tiempo=0;
        char[] nombre=new char[30];
        String nombrereceta="";
        Receta recetaEncontrada = null;
        try(RandomAccessFile buscar=new RandomAccessFile(docDAT,"r")) {
            while(buscar.getFilePointer()< docDAT.length()){
                for (int i=0;i<nombre.length;i++){
                    nombre[i] = buscar.readChar();
                }
                ids=buscar.readInt();
                int tiempo2=buscar.readInt();
                if(id==ids){
                    nombrereceta=new String(nombre).trim();
                    tiempo=tiempo2;
                    encontrado=true;
                    recetaEncontrada = new Receta(nombrereceta, ids, tiempo);

                }
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        if(encontrado==false){
            System.out.println("No existe el receta que deseas ver");
        }
        else{
            System.out.println(recetaEncontrada);
        }
    }

    private static void modificarTiempo(){
        try(RandomAccessFile mt=new RandomAccessFile(docDAT,"rw")) {
            System.out.println("Ingrese el id de la receta que deseas modificar");
            int seleccion=sc.nextInt();
            boolean encontrado=false;
            char[] nombre=new char[30];
            while(mt.getFilePointer()< docDAT.length()){
                for (int i=0;i<nombre.length;i++){
                    nombre[i] = mt.readChar();
                }
                int id=mt.readInt();
                int tiempo2=mt.readInt();
                if(seleccion==id){
                    encontrado=true;
                    mt.seek(mt.getFilePointer()-4);
                    System.out.println("Se a encontrado la receta, actualmente tiene de tiempo "+tiempo2);
                    System.out.println("Ingrese el tiempo que deseas modifcar");
                    int tiempo = sc.nextInt();
                    mt.writeInt(tiempo);
                    System.out.println("Se a cambiado correctamente tiempo");
                }
            }
            if(!encontrado){
                System.out.println("No existe el id de la receta");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void Añadir() {
        char[] nombre=new char[30];
        ArrayList<Integer> ids=new ArrayList<>();
        try(RandomAccessFile añadir=new RandomAccessFile(docDAT,"rw")) {
            while(añadir.getFilePointer()< docDAT.length()){
                for (int i=0;i<nombre.length;i++){
                    nombre[i] = añadir.readChar();
                }
                ids.add(añadir.readInt());
                int tiempo2=añadir.readInt();
            }
            sc.nextLine();
            System.out.println("Ingrese el nombre de la receta.");
            String nombre1=sc.nextLine();
            int nid= Collections.max(ids)+1;
            System.out.println("Ingrese el tiempo de elaboracion");
            int ntiempo=sc.nextInt();
            StringBuffer newnombre=new StringBuffer(nombre1);
            newnombre.setLength(30);
            añadir.writeChars(newnombre.toString());
            añadir.writeInt(nid);
            añadir.writeInt(ntiempo);
            System.out.println("Receta añadida con exito.");
            añadir.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static void Exportar() {

        try(RandomAccessFile exportar=new RandomAccessFile(docDAT,"r")) {
            if(docXML.exists()){
                docXML.delete();
                docXML.createNewFile();
            }else{
                docXML.createNewFile();
            }
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document xml = builder.newDocument();
            Element raiz = xml.createElement("Catalogo");
            xml.appendChild(raiz);
            Element recetas = xml.createElement("Recetas");
            raiz.appendChild(recetas);
            while(exportar.getFilePointer()< docDAT.length()){
                char[] nombres = new char[30];
                for (int i=0;i<nombres.length;i++){
                    nombres[i] = exportar.readChar();
                }
                String newreceta = new String(nombres).trim();
                int ids=exportar.readInt();
                int tiempo2=exportar.readInt();
                Element receta=xml.createElement("Receta");
                receta.setAttribute("id", String.valueOf(ids));
                recetas.appendChild(receta);
                Element nombre=xml.createElement("Nombre");
                nombre.setTextContent(newreceta);
                receta.appendChild(nombre);
                Element tiempo=xml.createElement("Tiempo");
                tiempo.setTextContent(String.valueOf(tiempo2));
                receta.appendChild(tiempo);
            }
            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.transform(new DOMSource(xml),new
                    StreamResult(new File(docXML.toURI())));
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (ParserConfigurationException e) {
            throw new RuntimeException(e);
        } catch (TransformerConfigurationException e) {
            throw new RuntimeException(e);
        } catch (TransformerException e) {
            throw new RuntimeException(e);
        }
        System.out.println("Exportado correctamente");
    }
    private static void metergson() {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        ArrayList<Configuracion> listaHistorial = new ArrayList<>();
        if (docJSON.exists() && docJSON.length() > 0) {
            try (FileReader mgeson = new FileReader(docJSON)) {
                Configuracion[] existentes = gson.fromJson(mgeson, Configuracion[].class);
                if (existentes != null) {
                    for (Configuracion c : existentes) {
                        listaHistorial.add(c);
                    }
                }
            } catch (Exception e) {
                System.out.println("Ha habido un error con el JSON");
            }
        }
        listaHistorial.add(configuracion);
        try (FileWriter fichero = new FileWriter(docJSON)) {
            gson.toJson(listaHistorial, fichero);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
