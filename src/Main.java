import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ExpressionTree expressionTree = new ExpressionTree();

        System.out.println("Binary Tree Calculator");
        System.out.print("Enter an expression: ");
        String input = scanner.nextLine();

        try {
            TreeNode root = expressionTree.buildTree(input);
            double result = expressionTree.evaluate(root);

            System.out.println("Inorder: " + expressionTree.inorder(root));
            System.out.println("Preorder: " + expressionTree.preorder(root));
            System.out.println("Postorder: " + expressionTree.postorder(root));

            if (result == (long) result) {
                System.out.println("Result: " + (long) result);
            } else {
                System.out.println("Result: " + result);
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }

        scanner.close();
    }
}

