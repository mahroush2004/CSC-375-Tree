import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class ExpressionTree {
    public TreeNode buildTree(String expression) {
        List<String> tokens = tokenize(expression);
        List<String> postfix = infixToPostfix(tokens);
        return buildFromPostfix(postfix);
    }

    public double evaluate(TreeNode node) {
        if (node == null) {
            throw new IllegalArgumentException("Invalid expression.");
        }

        if (isNumber(node.value)) {
            return Double.parseDouble(node.value);
        }

        double leftValue = evaluate(node.left);
        double rightValue = evaluate(node.right);

        return switch (node.value) {
            case "+" -> leftValue + rightValue;
            case "-" -> leftValue - rightValue;
            case "*" -> leftValue * rightValue;
            case "/" -> {
                if (rightValue == 0) {
                    throw new ArithmeticException("Division by zero.");
                }
                yield leftValue / rightValue;
            }
            default -> throw new IllegalArgumentException("Unknown operator: " + node.value);
        };
    }

    public String inorder(TreeNode node) {
        if (node == null) {
            return "";
        }

        if (isNumber(node.value)) {
            return node.value;
        }

        return "(" + inorder(node.left) + " " + node.value + " " + inorder(node.right) + ")";
    }

    public String preorder(TreeNode node) {
        if (node == null) {
            return "";
        }

        String left = preorder(node.left);
        String right = preorder(node.right);

        return join(node.value, left, right);
    }

    public String postorder(TreeNode node) {
        if (node == null) {
            return "";
        }

        String left = postorder(node.left);
        String right = postorder(node.right);

        return join(left, right, node.value);
    }

    private List<String> tokenize(String expression) {
        List<String> tokens = new ArrayList<>();
        int i = 0;

        while (i < expression.length()) {
            char ch = expression.charAt(i);

            if (Character.isWhitespace(ch)) {
                i++;
                continue;
            }

            if (Character.isDigit(ch) || ch == '.') {
                StringBuilder number = new StringBuilder();
                while (i < expression.length()) {
                    char current = expression.charAt(i);
                    if (Character.isDigit(current) || current == '.') {
                        number.append(current);
                        i++;
                    } else {
                        break;
                    }
                }
                tokens.add(number.toString());
                continue;
            }

            if (ch == '-' && isUnaryMinus(tokens, expression, i)) {
                StringBuilder number = new StringBuilder();
                number.append(ch);
                i++;

                while (i < expression.length()) {
                    char current = expression.charAt(i);
                    if (Character.isDigit(current) || current == '.') {
                        number.append(current);
                        i++;
                    } else {
                        break;
                    }
                }

                if (number.length() == 1) {
                    tokens.add("-");
                } else {
                    tokens.add(number.toString());
                }
                continue;
            }

            if (isOperator(String.valueOf(ch)) || ch == '(' || ch == ')') {
                tokens.add(String.valueOf(ch));
                i++;
                continue;
            }

            throw new IllegalArgumentException("Invalid character: " + ch);
        }

        return tokens;
    }

    private boolean isUnaryMinus(List<String> tokens, String expression, int index) {
        if (expression.charAt(index) != '-') {
            return false;
        }

        int next = index + 1;
        while (next < expression.length() && Character.isWhitespace(expression.charAt(next))) {
            next++;
        }

        if (next >= expression.length()) {
            return false;
        }

        char nextChar = expression.charAt(next);
        if (!Character.isDigit(nextChar) && nextChar != '.') {
            return false;
        }

        if (tokens.isEmpty()) {
            return true;
        }

        String prev = tokens.get(tokens.size() - 1);
        return isOperator(prev) || prev.equals("(");
    }

    private List<String> infixToPostfix(List<String> tokens) {
        List<String> output = new ArrayList<>();
        Stack<String> operators = new Stack<>();

        for (String token : tokens) {
            if (isNumber(token)) {
                output.add(token);
            } else if (isOperator(token)) {
                while (!operators.isEmpty()
                        && isOperator(operators.peek())
                        && precedence(operators.peek()) >= precedence(token)) {
                    output.add(operators.pop());
                }
                operators.push(token);
            } else if (token.equals("(")) {
                operators.push(token);
            } else if (token.equals(")")) {
                while (!operators.isEmpty() && !operators.peek().equals("(")) {
                    output.add(operators.pop());
                }

                if (operators.isEmpty() || !operators.peek().equals("(")) {
                    throw new IllegalArgumentException("Mismatched parentheses.");
                }

                operators.pop();
            } else {
                throw new IllegalArgumentException("Invalid token: " + token);
            }
        }

        while (!operators.isEmpty()) {
            if (operators.peek().equals("(") || operators.peek().equals(")")) {
                throw new IllegalArgumentException("Mismatched parentheses.");
            }
            output.add(operators.pop());
        }

        return output;
    }

    private TreeNode buildFromPostfix(List<String> postfix) {
        Stack<TreeNode> stack = new Stack<>();

        for (String token : postfix) {
            if (isNumber(token)) {
                stack.push(new TreeNode(token));
            } else if (isOperator(token)) {
                if (stack.size() < 2) {
                    throw new IllegalArgumentException("Invalid expression.");
                }

                TreeNode right = stack.pop();
                TreeNode left = stack.pop();

                TreeNode operatorNode = new TreeNode(token);
                operatorNode.left = left;
                operatorNode.right = right;

                stack.push(operatorNode);
            } else {
                throw new IllegalArgumentException("Invalid postfix token: " + token);
            }
        }

        if (stack.size() != 1) {
            throw new IllegalArgumentException("Invalid expression.");
        }

        return stack.pop();
    }

    private boolean isOperator(String token) {
        return token.equals("+") || token.equals("-") || token.equals("*") || token.equals("/");
    }

    private int precedence(String operator) {
        return switch (operator) {
            case "+", "-" -> 1;
            case "*", "/" -> 2;
            default -> 0;
        };
    }

    private boolean isNumber(String token) {
        try {
            Double.parseDouble(token);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String join(String... parts) {
        StringBuilder result = new StringBuilder();
        for (String part : parts) {
            if (part != null && !part.isBlank()) {
                if (result.length() > 0) {
                    result.append(" ");
                }
                result.append(part);
            }
        }
        return result.toString();
    }
}