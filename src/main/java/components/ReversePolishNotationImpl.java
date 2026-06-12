package components;

import org.apache.log4j.Logger;
import java.util.Stack;

public class ReversePolishNotationImpl implements ReversePolishNotation {

    private static final Logger logger = Logger.getLogger(ReversePolishNotationImpl.class);

    @Override
    public Double calcular(String expressio) throws Exception {
        logger.info("calcular - inici - expressio=" + expressio);

        if (expressio == null || expressio.trim().isEmpty()) {
            logger.error("calcular - expressio buida o nul·la");
            throw new Exception("L'expressió no pot ser buida");
        }

        Stack<Double> pila = new Stack<>();
        String[] tokens = expressio.trim().split("\\s+");

        for (String token : tokens) {
            if (esOperador(token)) {
                if (pila.size() < 2) {
                    logger.error("calcular - no hi ha suficients operands per " + token);
                    throw new Exception("Expressió invàlida: no hi ha prou operands");
                }
                double b = pila.pop();
                double a = pila.pop();
                pila.push(operar(a, b, token));
            } else {
                try {
                    pila.push(Double.parseDouble(token));
                } catch (NumberFormatException e) {
                    logger.error("calcular - token invàlid: " + token);
                    throw new Exception("Token invàlid: " + token);
                }
            }
        }

        if (pila.size() != 1) {
            logger.error("calcular - expressio mal formada");
            throw new Exception("Expressió mal formada");
        }

        double resultat = pila.pop();
        logger.info("calcular - fi - resultat=" + resultat);
        return resultat;
    }

    private boolean esOperador(String token) {
        return "+".equals(token) || "-".equals(token)
                || "*".equals(token) || "/".equals(token);
    }

    private double operar(double a, double b, String op) throws Exception {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) {
                    logger.fatal("calcular - divisio per zero");
                    throw new Exception("Divisió per zero");
                }
                return a / b;
            default:
                throw new Exception("Operador desconegut: " + op);
        }
    }
}