package interface_adapter.harvest;

import org.junit.jupiter.api.Test;
import use_case.harvest.HarvestFlowerInputData;

import static org.junit.jupiter.api.Assertions.assertEquals;

class HarvestControllerTest {

    @Test
    void executePassesPlotAndUsernameToTheUseCase() {
        final HarvestFlowerInputData[] received = new HarvestFlowerInputData[1];
        final HarvestController controller = new HarvestController(request -> received[0] = request);

        controller.execute(5, "tiffany");

        assertEquals(5, received[0].getPlotID());
        assertEquals("tiffany", received[0].getUsername());
    }
}