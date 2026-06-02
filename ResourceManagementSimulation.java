package org.cloudbus.cloudsim.examples;

import java.util.*;

import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

public class ResourceManagementSimulation {

    public static void main(String[] args) {

        try {
            // STEP 1: Initialize CloudSim
            int numUsers = 1;
            Calendar calendar = Calendar.getInstance();
            CloudSim.init(numUsers, calendar, false);

            // STEP 2: Create Datacenter
            Datacenter datacenter = createDatacenter("Datacenter_1");

            // STEP 3: Create Broker
            DatacenterBroker broker = createBroker();
            int brokerId = broker.getId();

            // STEP 4: Create VMs
            int numVMs = 5;
            List<Vm> vmList = createVMs(brokerId, numVMs);
            broker.submitVmList(vmList);

            // STEP 5: Create Cloudlets
            int numCloudlets = 10;
            List<Cloudlet> cloudletList = createCloudlets(brokerId, numCloudlets);
            broker.submitCloudletList(cloudletList);

            // STEP 6: Start Simulation
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            // STEP 7: Get Results
            List<Cloudlet> finishedCloudlets = broker.getCloudletReceivedList();

            // ---------- FORCE FAILURE ----------
            for (Cloudlet c : finishedCloudlets) {
                if (c.getCloudletId() % 3 == 0) { // Fail some cloudlets
                    c.setCloudletStatus(Cloudlet.FAILED);
                }
            }
            // -----------------------------------

            printResults(finishedCloudlets);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DATACENTER =================
    private static Datacenter createDatacenter(String name) throws Exception {

        List<Pe> peList = new ArrayList<>();
        peList.add(new Pe(0, new PeProvisionerSimple(1000)));

        Host host = new Host(
                0,
                new RamProvisionerSimple(4096),
                new BwProvisionerSimple(10000),
                1000000,
                peList,
                new VmSchedulerTimeShared(peList)
        );

        List<Host> hostList = new ArrayList<>();
        hostList.add(host);

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86",
                        "Linux",
                        "Xen",
                        hostList,
                        3.0,
                        0.05,
                        0.1,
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

    // ================= BROKER =================
    private static DatacenterBroker createBroker() throws Exception {
        return new DatacenterBroker("Broker_1");
    }

    // ================= VMs =================
    private static List<Vm> createVMs(int brokerId, int numVMs) {

        List<Vm> vmList = new ArrayList<>();

        for (int i = 0; i < numVMs; i++) {
            Vm vm = new Vm(
                    i,
                    brokerId,
                    1000,
                    1,
                    1024,
                    1000,
                    10000,
                    "Xen",
                    new CloudletSchedulerSpaceShared()
            );
            vmList.add(vm);
        }
        return vmList;
    }

    // ================= CLOUDLETS =================
    private static List<Cloudlet> createCloudlets(int brokerId, int numCloudlets) {

        List<Cloudlet> cloudletList = new ArrayList<>();
        UtilizationModel um = new UtilizationModelFull();

        for (int i = 0; i < numCloudlets; i++) {
            Cloudlet cloudlet = new Cloudlet(
                    i,
                    4000,
                    1,
                    300,
                    300,
                    um,
                    um,
                    um
            );
            cloudlet.setUserId(brokerId);
            cloudletList.add(cloudlet);
        }
        return cloudletList;
    }

    // ================= RESULTS =================
    private static void printResults(List<Cloudlet> cloudlets) {

        System.out.println("\n========== RESOURCE MANAGEMENT RESULTS ==========");
        System.out.println("Cloudlet ID | Status   | VM ID | Start Time | Finish Time");

        for (Cloudlet c : cloudlets) {
            System.out.println(
                    c.getCloudletId() + "\t\t"
                            + (c.getStatus() == Cloudlet.SUCCESS ? "SUCCESS" : "FAILED") + "\t"
                            + c.getVmId() + "\t"
                            + c.getExecStartTime() + "\t\t"
                            + c.getFinishTime()
            );
        }
    }
}