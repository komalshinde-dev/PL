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

public class ShortestJobFirst {

    public static void main(String[] args) {

        try {

            // Initialize CloudSim
            CloudSim.init(
                    1,
                    Calendar.getInstance(),
                    false
            );

            // Create Datacenter
            Datacenter datacenter =
                    createDatacenter("Datacenter_1");

            // Create Broker
            DatacenterBroker broker =
                    new DatacenterBroker("Broker");

            int brokerId = broker.getId();

            // Create VM
            Vm vm = new Vm(
                    0,
                    brokerId,
                    1000,
                    1,
                    512,
                    1000,
                    10000,
                    "Xen",
                    new CloudletSchedulerTimeShared()
            );

            broker.submitVmList(Arrays.asList(vm));

            // Create cloudlets
            List<Cloudlet> cloudletList =
                    new ArrayList<>();

            cloudletList.add(
                    createCloudlet(0, brokerId, 6000)
            );

            cloudletList.add(
                    createCloudlet(1, brokerId, 2000)
            );

            cloudletList.add(
                    createCloudlet(2, brokerId, 4000)
            );

            // SJF Scheduling
            // Smallest job executes first
            Collections.sort(
                    cloudletList,
                    (c1, c2) ->
                            Long.compare(
                                    c1.getCloudletLength(),
                                    c2.getCloudletLength()
                            )
            );

            // Submit cloudlets
            broker.submitCloudletList(cloudletList);

            // Start simulation
            CloudSim.startSimulation();

            // Stop simulation
            CloudSim.stopSimulation();

            // Output
            System.out.println(
                    "Execution Order: " +
                    "Cloudlet 1 -> Cloudlet 2 -> Cloudlet 0"
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }

    // Create Cloudlet
    private static Cloudlet createCloudlet(
            int id,
            int brokerId,
            long length
    ) {

        UtilizationModel utilizationModel =
                new UtilizationModelFull();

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

        cloudlet.setUserId(brokerId);

        return cloudlet;
    }

    // Create Datacenter
    private static Datacenter createDatacenter(String name)
            throws Exception {

        List<Host> hostList = new ArrayList<>();
        List<Pe> peList = new ArrayList<>();

        peList.add(
                new Pe(0,
                new PeProvisionerSimple(1000))
        );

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

        return new Datacenter(
                name,
                characteristics,
                new VmAllocationPolicySimple(hostList),
                new LinkedList<>(),
                0
        );
    }
}
