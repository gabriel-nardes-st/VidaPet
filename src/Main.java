public class Main {
    public static void main(String[] args) {
        var clinica = new ClinicaVeterinaria();
        Menu menu = new Menu(clinica);
        menu.exibirMenu();
    }
}
