package org.cloudbus.cloudsim.examples;

// Import CloudSim packages
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;

// Import provisioner classes
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;

// Import Java utility classes
import java.util.*;

public class PriorityScheduling {

    // Main method
    public static void main(String[] args) {

        try {

            // Number of cloud users
            int numUser = 1;

            // Current date and time
            Calendar calendar = Calendar.getInstance();

            // Disable tracing events
            boolean traceFlag = false;

            // Initialize CloudSim library
            CloudSim.init(numUser, calendar, traceFlag);

            // Create Datacenter
            Datacenter datacenter =
                    createDatacenter("Datacenter_1");

            // Create Broker
            DatacenterBroker broker =
                    new DatacenterBroker("Broker");

            // Get Broker ID
            int brokerId = broker.getId();

            // Create Virtual Machine
            Vm vm = new Vm(
                    0,                      // VM ID
                    brokerId,               // Broker ID
                    1000,                   // MIPS
                    1,                      // Number of CPUs
                    512,                    // RAM
                    1000,                   // Bandwidth
                    10000,                  // Storage
                    "Xen",                  // VMM
                    new CloudletSchedulerTimeShared()
            );

            // Submit VM to broker
            broker.submitVmList(Arrays.asList(vm));

            // Create cloudlet list
            List<Cloudlet> cloudletList =
                    new ArrayList<>();

            // Add cloudlets with different lengths
            cloudletList.add(
                    createCloudlet(0, brokerId, 4000)
            );

            cloudletList.add(
                    createCloudlet(1, brokerId, 1000)
            );

            cloudletList.add(
                    createCloudlet(2, brokerId, 2000)
            );

            // Priority Scheduling
            // Smaller cloudlet length = Higher priority
            Collections.sort(
                    cloudletList,
                    Comparator.comparingLong(
                            Cloudlet::getCloudletLength
                    )
            );

            // Submit cloudlets to broker
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Stop simulation
            CloudSim.stopSimulation();

            // Get completed cloudlets
            List<Cloudlet> result =
                    broker.getCloudletReceivedList();

            // Print output
            System.out.println(
                    "Priority Scheduling Output:"
            );

            for (Cloudlet c : result) {

                System.out.println(
                        "Cloudlet "
                                + c.getCloudletId()
                                + " finished"
                );
            }

        } catch (Exception e) {

            // Print error if occurs
            e.printStackTrace();
        }
    }

    // Method to create cloudlets
    private static Cloudlet createCloudlet(
            int id,
            int brokerId,
            long length
    ) {

        // Full resource utilization model
        UtilizationModel utilizationModel =
                new UtilizationModelFull();

        // Create cloudlet
        Cloudlet cloudlet = new Cloudlet(
                id,
                length,
                1,
                300,
                300,
                utilizationModel,
                utilizationModel,
                utilizationModel
        );

        // Assign broker ID
        cloudlet.setUserId(brokerId);

        return cloudlet;
    }

    // Method to create datacenter
    private static Datacenter createDatacenter(
            String name
    ) throws Exception {

        // Host list
        List<Host> hostList =
                new ArrayList<>();

        // Processing Element list
        List<Pe> peList =
                new ArrayList<>();

        // Add one CPU with 1000 MIPS
        peList.add(
                new Pe(
                        0,
                        new PeProvisionerSimple(1000)
                )
        );

        // Create Host
        hostList.add(
                new Host(
                        0,
                        new RamProvisionerSimple(2048),
                        new BwProvisionerSimple(10000),
                        1000000,
                        peList,
                        new VmSchedulerTimeShared(peList)
                )
        );

        // Datacenter characteristics
        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86",
                        "Linux",
                        "Xen",
                        hostList,
                        10.0,
                        3.0,
                        0.05,
                        0.001,
                        0.0
                );

        // Create Datacenter
        return new Datacenter(
                name,
                characteristics,
                new VmAllocationPolicySimple(hostList),
                new LinkedList<Storage>(),
                0
        );
    }
}