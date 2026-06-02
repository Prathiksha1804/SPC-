package org.cloudbus.cloudsim.examples;



import java.util.*;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;


public class SJFScheduling {

    public static void main(String[] args) {

        try {
            // 1. Initialize CloudSim
            CloudSim.init(1, Calendar.getInstance(), false);

            // 2. Create Datacenter
            createDatacenter("Datacenter_0");

            // 3. Create Broker
            DatacenterBroker broker = new DatacenterBroker("SJF_Broker");

            // 4. Create VM
            Vm vm = new Vm(
                    0,
                    broker.getId(),
                    1000,
                    1,
                    512,
                    1000,
                    10000,
                    "Xen",
                    new CloudletSchedulerTimeShared()
            );

            broker.submitVmList(Collections.singletonList(vm));

            // 5. Create Cloudlets
            List<Cloudlet> cloudletList = new ArrayList<>();
            UtilizationModel um = new UtilizationModelFull();

            cloudletList.add(new Cloudlet(0, 40000, 1, 300, 300, um, um, um));
            cloudletList.add(new Cloudlet(1, 5000, 1, 300, 300, um, um, um));
            cloudletList.add(new Cloudlet(2, 15000, 1, 300, 300, um, um, um));

            // 6. SJF Scheduling (Shortest Job First)
            cloudletList.sort(Comparator.comparingLong(Cloudlet::getCloudletLength));

            for (Cloudlet cloudlet : cloudletList) {
                cloudlet.setUserId(broker.getId());
                cloudlet.setVmId(vm.getId());
            }

            broker.submitCloudletList(cloudletList);

            // 7. Start Simulation
            CloudSim.startSimulation();

            // 8. Print Results
            System.out.println("\n========== SJF Scheduling Result ==========");
            for (Cloudlet c : broker.getCloudletReceivedList()) {
                System.out.println(
                        "Cloudlet ID: " + c.getCloudletId() +
                        " | Length: " + c.getCloudletLength() +
                        " | Finish Time: " + c.getFinishTime()
                );
            }

            CloudSim.stopSimulation();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static Datacenter createDatacenter(String name) throws Exception {

        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerSimple(1000)));

        Host host = new Host(
                0,
                new RamProvisionerSimple(2048),
                new BwProvisionerSimple(10000),
                1000000,
                peList,
                new VmSchedulerTimeShared(peList)
        );

        List<Host> hostList = Collections.singletonList(host);

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86",
                        "Linux",
                        "Xen",
                        hostList,
                        3.0,
                        0.0,
                        0.0,
                        0.1,
                        0.1
                );

        return new Datacenter(
                name,
                characteristics,
                new VmAllocationPolicySimple(hostList),
                new LinkedList<Storage>(),
                0
        );
    }
}