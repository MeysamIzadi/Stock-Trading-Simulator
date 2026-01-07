import java.util.regex.Pattern;

import socketServer.CommandComponents;

import java.util.Scanner;
import java.util.regex.Matcher;

public class Test {
	public static void main(String[] args) {
		Scanner scanner = new Scanner(System.in);
		String inputString = scanner.nextLine();
		Pattern pattern = Pattern.compile("-id (\\d{10}) -userNewName ([\\w\\s]+)");
		Matcher matcher;
		matcher = pattern.matcher(inputString);
		matcher.find();
		System.out.println("ID: " + matcher.group(1));
	}
}
