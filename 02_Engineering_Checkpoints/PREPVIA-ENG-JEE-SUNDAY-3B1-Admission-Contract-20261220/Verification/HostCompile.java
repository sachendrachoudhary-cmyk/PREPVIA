import javax.tools.*;
import java.util.*;
public class HostCompile {
    public static void main(String[] args) {
        JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IllegalStateException("JDK compiler module not present");
        int result=compiler.run(null,System.out,System.err,args);
        if(result!=0) System.exit(result);
    }
}
