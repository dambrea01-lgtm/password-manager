
package com.passwordmanager;

import java.util.Scanner;

/**
 * Main entry point of the Password Manager application.
 */
public class Main{

    /**
     * Starts the Password Manager application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args){

        Scanner scanner = new Scanner(System.in);

        System.out.println("==============================");
        System.out.println("       PASSWORD MANAGER");
        System.out.println("==============================");
        System.out.println("1. Añadir contraseña");
        System.out.println("2. Ver contraseñas");
        System.out.println("3. Buscar contraseña");
        System.out.println("4. Eliminar contraseña");
        System.out.println("0. Salir");
        System.out.println("==============================");

        System.out.print("Selecciona una opción: ");

        int option = scanner.nextInt();

        switch (option) {
            case 1:
                System.out.println("Has seleccionado: Añadir contraseña");
                break;
            case 2:
                System.out.println("Has seleccionado: Ver contraseñas");
                break;
            case 3:
                System.out.println("Has seleccionado: Buscar contraseña");
                break;
            case 4:
                System.out.println("Has seleccionado: Eliminar contraseña");
                break;
            case 0:
                System.out.println("Saliendo del Password Manager...");
                break;
            default:
                System.out.println("Opción no válida.");
        }

        scanner.close();
    }
}