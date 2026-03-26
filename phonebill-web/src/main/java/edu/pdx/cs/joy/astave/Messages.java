package edu.pdx.cs.joy.astave;

/**
 * Class for formatting messages on the server side.  This is mainly to enable
 * test methods that validate that the server returned expected strings.
 */
// TODO Consider either removing this module or migrating all error messages here. I kinda like the idea of a localization folder!
public class Messages
{
    /**
     * Template message for missing arguments.
     * @param parameterName name of missing argument (<code>Customer</code>, <code>Caller</code>, <code>Callee</code>, <code>Begin</code>, or <code>End</code>.
     * @return Error message describing which argument is missing.
     */
    public static String missingRequiredParameter( String parameterName )
    {
        return String.format("The required parameter \"%s\" is missing", parameterName);
    }
}