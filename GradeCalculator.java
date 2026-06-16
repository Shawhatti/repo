
import java.io.File;
import java.io.FileNotFoundException;
import java.io.PrintWriter;
import java.util.Scanner;

public class GradeCalculator
{
    public static void main(String[] args)
    {
        Scanner keyboard = new Scanner(System.in);

        String courseName = "";
        int numCategories = 3;

        String configCat1 = "Projects";
        String configCat2 = "Quizzes";
        String configCat3 = "Exams";

        int weight1 = 40;
        int weight2 = 30;
        int weight3 = 30;

        boolean defaultConfigUsed = false;

        // Read configuration file
        try
        {
            Scanner configFile = new Scanner(new File("gradeconfig.txt"));

            courseName = configFile.nextLine();

            if (configFile.hasNextInt())
            {
                numCategories = configFile.nextInt();
            }
            else
            {
                throw new Exception();
            }

            if (numCategories >= 1)
            {
                configCat1 = configFile.next();
                weight1 = configFile.nextInt();
            }

            if (numCategories >= 2)
            {
                configCat2 = configFile.next();
                weight2 = configFile.nextInt();
            }

            if (numCategories >= 3)
            {
                configCat3 = configFile.next();
                weight3 = configFile.nextInt();
            }

            if ((weight1 + weight2 + weight3) != 100)
            {
                throw new Exception();
            }

            configFile.close();
        }
        catch (Exception e)
        {
            defaultConfigUsed = true;

            courseName = "Default Course";

            numCategories = 3;

            configCat1 = "Projects";
            configCat2 = "Quizzes";
            configCat3 = "Exams";

            weight1 = 40;
            weight2 = 30;
            weight3 = 30;

            System.out.println("Configuration file missing or invalid.");
            System.out.println("Using default configuration.");
        }

        String firstName = "";
        String lastName = "";

        double average1 = 0;
        double average2 = 0;
        double average3 = 0;

        double overallAverage = 0;

        // Read student input file
        try
        {
            Scanner inputFile = new Scanner(new File("grades_input.txt"));

            firstName = inputFile.nextLine();
            lastName = inputFile.nextLine();

            for (int categoryCounter = 1; categoryCounter <= numCategories; categoryCounter++)
            {
                String categoryName = inputFile.next();

                int numberOfScores = inputFile.nextInt();

                double total = 0;

                boolean validCategory = false;

                if (categoryCounter == 1 && categoryName.equals(configCat1))
                {
                    validCategory = true;
                }
                else if (categoryCounter == 2 && categoryName.equals(configCat2))
                {
                    validCategory = true;
                }
                else if (categoryCounter == 3 && categoryName.equals(configCat3))
                {
                    validCategory = true;
                }

                if (!validCategory)
                {
                    System.out.println("Invalid category found: " + categoryName);

                    for (int i = 1; i <= numberOfScores; i++)
                    {
                        inputFile.nextDouble();
                    }

                    continue;
                }

                for (int i = 1; i <= numberOfScores; i++)
                {
                    total += inputFile.nextDouble();
                }

                double average = total / numberOfScores;

                if (categoryCounter == 1)
                {
                    average1 = average;
                    overallAverage += average * weight1 / 100.0;
                }
                else if (categoryCounter == 2)
                {
                    average2 = average;
                    overallAverage += average * weight2 / 100.0;
                }
                else if (categoryCounter == 3)
                {
                    average3 = average;
                    overallAverage += average * weight3 / 100.0;
                }
            }

            inputFile.close();
        }
        catch (FileNotFoundException e)
        {
            System.out.println("Error: grades_input.txt could not be opened.");
            keyboard.close();
            return;
        }

        String baseGrade;

        if (overallAverage >= 90)
        {
            baseGrade = "A";
        }
        else if (overallAverage >= 80)
        {
            baseGrade = "B";
        }
        else if (overallAverage >= 70)
        {
            baseGrade = "C";
        }
        else if (overallAverage >= 60)
        {
            baseGrade = "D";
        }
        else
        {
            baseGrade = "F";
        }

        String response;

        do
        {
            System.out.print("Apply +/- grading? (Y/N): ");
            response = keyboard.nextLine().trim().toUpperCase();

            if (!response.equals("Y") && !response.equals("N"))
            {
                System.out.println("Invalid input. Please enter Y or N.");
            }

        } while (!response.equals("Y") && !response.equals("N"));

        String finalGrade = baseGrade;

        if (response.equals("Y") && !baseGrade.equals("F"))
        {
            double decimalPart = overallAverage % 10;

            if (decimalPart >= 8)
            {
                finalGrade = baseGrade + "+";
            }
            else if (decimalPart < 2)
            {
                finalGrade = baseGrade + "-";
            }
        }

        String report =
                "Course Name: " + courseName + "\n" +
                "Student Name: " + firstName + " " + lastName + "\n\n" +

                configCat1 + " Average: " +
                String.format("%.2f", average1) +
                " Weight: " + weight1 + "%\n" +

                configCat2 + " Average: " +
                String.format("%.2f", average2) +
                " Weight: " + weight2 + "%\n" +

                configCat3 + " Average: " +
                String.format("%.2f", average3) +
                " Weight: " + weight3 + "%\n\n" +

                "Overall Average: " +
                String.format("%.2f", overallAverage) + "\n" +

                "Base Grade: " + baseGrade + "\n" +
                "Final Grade: " + finalGrade + "\n" +
                "Default Configuration Used: " + defaultConfigUsed;

        System.out.println();
        System.out.println(report);

        try
        {
            PrintWriter outputFile = new PrintWriter("grades_report.txt");

            outputFile.println(report);

            outputFile.close();

            System.out.println("\nReport written to grades_report.txt");
        }
        catch (FileNotFoundException e)
        {
            System.out.println("Unable to create report file.");
        }

        keyboard.close();
    }
}

