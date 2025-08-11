package org.example;

import org.example.service.BibliotecaService;
import org.example.service.BusinessException;

import java.util.Scanner;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) {
        //TIP Press <shortcut actionId="ShowIntentionActions"/> with your caret at the highlighted text
        // to see how IntelliJ IDEA suggests fixing it.
        BibliotecaService service = new BibliotecaService();
        Scanner sc = new Scanner(System.in);
        int op = 0;

        while(op!=7){
            System.out.println("\\n=== Biblioteca ===");
            System.out.println("1) Agregar libro");
            System.out.println("2) Listar libros activos");
            System.out.println("3) Prestar libro");
            System.out.println("4) Devolver libro");
            System.out.println("5) Desactivar libro");
            System.out.println("6) Reactivar libro");
            System.out.println("7) Salir");
            System.out.print("Opción: ");

            try{
                op = Integer.parseInt(sc.nextLine());
            } catch(Exception e){
                op = 0;
            }

            try {
                switch(op){
                    case 1 ->{
                        System.out.println("Título: "); String title = sc.nextLine();
                        System.out.println("Autor: "); String author = sc.nextLine();
                        System.out.println("ISBN: "); String isbn = sc.nextLine();
                        service.addBook(title, author, isbn);
                    }
                    case 2 -> service.listActiveBooks();
                    case 3 -> {
                        System.out.print("Titulo a prestar: ");
                        service.loanByTitle(sc.nextLine());
                    }
                    case 4 -> {
                        System.out.print("Título a devolver: ");
                        service.returnByTitle(sc.nextLine());
                    }
                    case 5 -> {
                        System.out.print("Titulo a desactivar: ");
                        service.deactivateByTitle(sc.nextLine());
                    }
                    case 6 -> {
                        System.out.print("Titulo a reactivar: ");
                        service.reactivateByTitle(sc.nextLine());
                    }
                    case 7 -> System.out.println("Adiós!");
                    default -> System.out.println("Opcion inválida");

                }
            }catch(BusinessException be){
                System.out.println("Regla de negocio" + be.getMessage());
            }catch(Exception e){
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}