package classes;

import java.util.Scanner;

/**
 *  Displays to and take information from the user regarding the park
 * 
 *  @author Katie Smith (ksmith08)
 *  @version Nov 12, 2026
 */
public class ParkView {

    /**
     * Thrown when the user's input ends, such as after Ctrl+Z on Windows or
     * Ctrl+D on Mac and Linux, so the menu can stop cleanly
     */
    public static class InputEndedException extends RuntimeException
    {
        private static final long serialVersionUID = 1L;

        /**
         * creates the exception with a message saying input ended
         */
        public InputEndedException()
        {
            super("Input ended");
        }
    }

    private final Scanner input;

    /**
     * instantiates the scanner to take in user input
     */
    public ParkView() 
    {
        input = new Scanner(System.in);
    }

    /**
     * Shows the main options the user can select
     */
    public void showOptions() 
    {
        System.out.println();
        System.out.println("User options:");
        System.out.println("1. Show attractions");
        System.out.println("2. Show details of a specific attraction");
        System.out.println("3. Add an attraction");
        System.out.println("4. Remove an attraction");
        System.out.println("5. Open an attraction");
        System.out.println("6. Close an attraction");
        System.out.println("7. Open the park");
        System.out.println("8. Close the park");
        System.out.println("9. Add a visitor to an attraction's line");
        System.out.println("10. Advance time");
        System.out.println("11. Show ride statistics");
        System.out.println("12. Show visitors");
        System.out.println("0. Quit");
    }
    
    
    /**
     * Shows the list of attractions that are currently in the park
     * 
     * @param attractions array of attractions that are in the park
     */
    public void showAttractions(Attraction[] attractions)
    {
        if(attractions == null)
        {
            throw new IllegalArgumentException();
        }
            
        for(int i = 0; i < attractions.length; i++)
        {
            Attraction attraction = attractions[i];
            System.out.println("ID " + attraction.getId() + ": "
                + attraction.getName() + " (" + openOrClosed(attraction)
                + ") - " + attraction.getCapacity() + " riders per round, "
                + attraction.getDuration() + " min ride");
        }
    }


    /**
     * Shows the details of a specific attraction
     *
     * @param attraction what attraction to display the details for
     */
    public void showAttractionDetails(Attraction attraction)
    {
        if(attraction == null)
        {
            throw new IllegalArgumentException();
        }

        System.out.println("Attraction " + attraction.getId() + ": "
            + attraction.getName());
        System.out.println("  Status: " + openOrClosed(attraction));
        System.out.println("  Capacity: " + attraction.getCapacity()
            + " riders per round");
        System.out.println("  Ride length: " + attraction.getDuration()
            + " minutes");
        System.out.println("  Regular line: " + attraction.getLineSize(false)
            + " waiting");
        System.out.println("  Fast pass line: " + attraction.getLineSize(true)
            + " waiting");
        System.out.println("  Time left in current round: "
            + attraction.getCurrDuration() + " minutes");
        System.out.println("  Wait if you join the regular line now: "
            + attraction.remainingTime(false) + " minutes ("
            + attraction.remainingRounds(false) + " rounds)"
            + ridersNeededNote(attraction.ridersNeeded(false)));
        System.out.println("  Wait if you join the fast pass line now: "
            + attraction.remainingTime(true) + " minutes ("
            + attraction.remainingRounds(true) + " rounds)"
            + ridersNeededNote(attraction.ridersNeeded(true)));
    }


    /**
     * gives a note saying how many more riders a round needs before it can
     * start
     *
     * @param needed the number of riders still needed
     *
     * @return String the note, or an empty String if no riders are needed
     */
    private String ridersNeededNote(int needed)
    {
        if(needed == 0)
        {
            return "";
        }
        if(needed == 1)
        {
            return ", after 1 more rider joins";
        }
        return ", after " + needed + " more riders join";
    }


    /**
     * gives a word describing whether an attraction is open
     *
     * @param attraction the attraction to describe
     *
     * @return String "open" if the attraction is active, "closed" if not
     */
    private String openOrClosed(Attraction attraction)
    {
        if(attraction.getActive())
        {
            return "open";
        }
        return "closed";
    }

    
    /**
     * Shows the statistics of a specific attraction
     *
     * @param attraction what attraction to display the statistics for
     */
    public void showStatistics(Attraction attraction)
    {
        if(attraction == null)
        {
            throw new IllegalArgumentException();
        }

        System.out.println(attraction.getName() + " (ID "
            + attraction.getId() + ")");
        for(Statistic statistic : attraction.getStatistics())
        {
            System.out.println("  " + statistic.getName() + ": "
                + formatNumber(statistic.getValue()));
        }
    }


    /**
     * gives a number without a decimal if it is whole, or rounded to one
     * decimal place if it is not
     *
     * @param value the number to format
     *
     * @return String the formatted number
     */
    private String formatNumber(float value)
    {
        if(value == Math.rint(value))
        {
            return String.valueOf((long) value);
        }
        return String.valueOf(Math.round(value * 10) / 10.0);
    }


    /**
     * Shows the list of visitors that are currently in the park, one line
     * each, with where they are in their visit
     *
     * @param visitors array of visitors that are in the park
     */
    public void showVisitors(Visitor[] visitors)
    {
        if(visitors == null)
        {
            throw new IllegalArgumentException();
        }

        for(int i = 0; i < visitors.length; i++)
        {
            if(visitors[i] != null)
            {
                System.out.println(describeVisitor(visitors[i]));
            }
        }
    }


    /**
     * gives a line describing a visitor and where they are in their visit
     *
     * @param visitor the visitor to describe
     *
     * @return String the visitor's ID, name, pass, and status
     */
    private String describeVisitor(Visitor visitor)
    {
        String pass = visitor.getFastPass() ? "fast pass" : "regular";
        String start = "ID " + visitor.getId() + ": " + visitor.getName()
            + " (" + pass + ") - ";
        String waited = formatNumber(visitor.getTimeWaited());

        switch(visitor.getStatus())
        {
            case WAITING:
                return start + "waiting for " + visitor.getAttractionName()
                    + ", " + waited + " of " + minutesText(visitor.getMaxWaitTime())
                    + " so far";
            case RODE:
                return start + "rode " + visitor.getAttractionName()
                    + " after waiting " + minutesText(visitor.getTimeWaited());
            case GAVE_UP:
                return start + "gave up on " + visitor.getAttractionName()
                    + " after waiting " + minutesText(visitor.getTimeWaited());
            default:
                return start + "not in a line, will wait up to "
                    + minutesText(visitor.getMaxWaitTime());
        }
    }


    /**
     * gives a number of minutes with the right word after it
     *
     * @param minutes the number of minutes
     *
     * @return String such as "1 minute" or "2.5 minutes"
     */
    private String minutesText(float minutes)
    {
        String number = formatNumber(minutes);
        if(number.equals("1"))
        {
            return number + " minute";
        }
        return number + " minutes";
    }

    
    /**
     * displays a message to the user
     * 
     * @param message the message to be displayed
     */
    public void showMessage(String message) 
    {
        System.out.println(message);
    }


    /**
     * reads the next line the user types
     *
     * @return String the line, without the Enter key
     *
     * @throws InputEndedException if the input has ended
     */
    private String readLine()
    {
        if(!input.hasNextLine())
        {
            throw new InputEndedException();
        }
        return input.nextLine();
    }


    /**
     * asks the user "yes or no" to receive confirmation
     *
     * @return boolean true/false corresponds with the user's answer (yes/no)
     *
     * @throws InputEndedException if the input ends before a valid answer
     */
    public boolean promptConfirmation() 
    {
        System.out.println("Enter yes(Y) or no(N)");
        // Accepts lowercase too, so "y" and "n" work
        String response = readLine().trim().toUpperCase();

        while(!response.equals("Y") && !response.equals("N"))
        {
            System.out.println("Your response must be formatted as Y or N. Please try again: ");
            response = readLine().trim().toUpperCase();
        }
        
        if(response.equals("Y"))
        {
            return true;
        }
        return false;
    }

    
    /**
     * creates a string prompt
     * 
     * @param chars character limit
     * 
     * @return String the entered letters as a String
     *
     * @throws InputEndedException if the input ends before a valid answer
     */
    public String promptString(int chars) 
    {
        System.out.println("Enter your message: ");
        String string = readLine();
        
        while(string.length() > chars )
        {
            System.out.println("That exceeds the character limit. Please try again: ");
            string = readLine();
        }
        
        return string;
    }

    
    /**
     * establishes whether a given integer is within range
     * 
     * @param min low end of the range
     * 
     * @param max high end of the range
     * 
     * @return int the entered number when completed
     *
     * @throws InputEndedException if the input ends before a valid answer
     */
    public int promptIntRange(int min, int max)
    {
        System.out.println("Enter a number (" + min + "-" + max + "): ");

        // Reads the whole line so the Enter key is never left behind for
        // the next prompt, and so letters re-prompt instead of crashing.
        while(true)
        {
            String line = readLine().trim();
            try
            {
                int value = Integer.parseInt(line);
                if(value >= min && value <= max)
                {
                    return value;
                }
                System.out.println("That is not within range. Please try again:  ");
            }
            catch(NumberFormatException e)
            {
                System.out.println("That is not a whole number. Please try again:  ");
            }
        }
    }

    
    /**
     * establishes whether a given float is within range
     * 
     * @param min low end of range
     * 
     * @param max high end of range
     * 
     * @return float the entered number when completed
     *
     * @throws InputEndedException if the input ends before a valid answer
     */
    public float promptFloatRange(float min, float max)
    {
        System.out.println("Enter a number (" + min + "-" + max + "): ");

        // Reads the whole line so the Enter key is never left behind for
        // the next prompt, and so letters re-prompt instead of crashing.
        while(true)
        {
            String line = readLine().trim();
            try
            {
                float value = Float.parseFloat(line);
                // Written this way so "NaN" is rejected too.
                if(value >= min && value <= max)
                {
                    return value;
                }
                System.out.println("That is not within range. Please try again:  ");
            }
            catch(NumberFormatException e)
            {
                System.out.println("That is not a number. Please try again:  ");
            }
        }
    }
}
