import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;
import java.util.*;

public class CloudSimAnonymizationExample {

    // Data Model
    static class Person {
        String name;
        int age;
        String zip;

        Person(String name, int age, String zip) {
            this.name = name;
            this.age = age;
            this.zip = zip;
        }

        @Override
        public String toString() {
            return name + ", " + age + ", " + zip;
        }
    }

    // Return anonymized copy
    static List<Person> anonymizeData(List<Person> original) {
        List<Person> anonymized = new ArrayList<>();

        for (Person p : original) {
            String maskedName = p.name.charAt(0) + "***";
            int ageGroup = (p.age / 10) * 10;
            String maskedZip = p.zip.substring(0, 3) + "***";

            anonymized.add(new Person(maskedName, ageGroup, maskedZip));
        }

        return anonymized;
    }

    // Create Cloudlets
    static List<Cloudlet> createCloudlets(int brokerId, int count) {
        List<Cloudlet> cloudlets = new ArrayList<>();

        for (int i = 0; i < count; i++) {
            Cloudlet cloudlet = new Cloudlet(
                    i,
                    4000,
                    1,
                    300,
                    300,
                    new UtilizationModelFull(),
                    new UtilizationModelFull(),
                    new UtilizationModelFull()
            );
            cloudlet.setUserId(brokerId);
            cloudlets.add(cloudlet);
        }

        return cloudlets;
    }

    public static void main(String[] args) throws Exception {

        CloudSim.init(1, Calendar.getInstance(), false);

        // Create Host
        List<Pe> peList = Collections.singletonList(
                new Pe(0, new PeProvisionerSimple(1000))
        );

        Host host = new Host(
                0,
                new RamProvisionerSimple(2048),
                new BwProvisionerSimple(10000),
                1000000,
                peList,
                new VmSchedulerTimeShared(peList)
        );

        Datacenter datacenter = new Datacenter(
                "Datacenter",
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        Collections.singletonList(host),
                        10, 3, 0.05, 0.001, 0
                ),
                new VmAllocationPolicySimple(Collections.singletonList(host)),
                new LinkedList<>(),
                0
        );

        DatacenterBroker broker = new DatacenterBroker("Broker");

        // Original Data
        List<Person> data = Arrays.asList(
                new Person("Alice", 23, "560001"),
                new Person("Bob", 25, "560002")
        );

        // Anonymize
        List<Person> anonymizedData = anonymizeData(data);

        System.out.println("Anonymized Data:");
        anonymizedData.forEach(System.out::println);

        // Create VM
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

        // Create and submit Cloudlets
        List<Cloudlet> cloudlets = createCloudlets(broker.getId(), anonymizedData.size());
        broker.submitCloudletList(cloudlets);

        CloudSim.startSimulation();
        CloudSim.stopSimulation();

        System.out.println("Simulation Completed Successfully!");
    }
}
