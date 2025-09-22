package Calculo;



public class CalculoInss {
    public static double calcular(double salarioBruto) {
        if (salarioBruto <= 1412.00)
            return salarioBruto * 0.075;
        else if (salarioBruto <= 2666.68)
            return salarioBruto * 0.09;
        else if (salarioBruto <= 4000.00)
            return salarioBruto * 0.12;
        else
            return salarioBruto * 0.14;
    }
}