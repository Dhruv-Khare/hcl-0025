import org.junit.jupiter.api.Test;
import com.hcl.Calc;
import static org.junit.jupiter.api.Assertions.*;


public class CalcTest{
    @Test
    public void sumTest(){
        Calc obj=new Calc();
        int res=obj.sum(10,20);
        assertEquals(30,res);
    }
}