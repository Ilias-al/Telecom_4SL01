
### Ilias AL QARAOUI
# 4SL01 : Robot Factory
### The project :
The project uses :
- **Eclipse 2026-09**
- **Spring Boot 4.1.2**
- **Jackson 2.21**
- **Kafka 2.13-3.9.0**
(Some versions are different from the one used in the Exercices, and some code shown in the Exercices did not work for these versions)

This project is composed of 4 main applications all in differents folders:
- **1 - default simulator application** in *"fr.tp.inf112.projects.robotsim"*
- **2 - persistance server**            in *"MyPersistenceServer"*
- **3 - spring boot server**            in *"fr.tp.slr201.projects.robotsim.service.simulation"*
- **4 - client application (kafka subscriber)**      in *"Client"*

### How to launch :
- **Launch the default simulator application** :
  Simply launch the **Simulator Application** in Eclipse
>
- **Launch the default simulator application with Data Persistance** :
  Launch **MyPersistenceServer** and the **Simulator Application** in Eclipse
>
- **Launch the full distributed application with Kafka** :
  Launch the **Zookeeper** and the **kafka server** in two terminals :
  - bin/zookeeper-server-start.sh config/zookeeper.properties
  - bin/kafka-server-start.sh config/server.properties
  
  Launch in this order in Eclipse :
  - **MyPersistenceServer**
  - **Spring Boot Server**
  - **Client Application** (kafka subscriber)

### What is implemented :
- **Deadlock freedom** : Two robots cannot be in the same place, and when a deadlock is detected, each robot will try to find a free neighbour position in the 4 adjacents cases around
- **Persistance** : Factories can be load and saved in the persistance server file system *"MyPersistenceServer/ServerFileSystem"*
- **Kafka** :  The spring boot server uses kafka to send the factories to the client. However the other communications between them (StartAnimation/StopAnimation, Save/Open) still uses synchronous HTTP. The communication between the persistence server and the spring boot server is thought socket.
