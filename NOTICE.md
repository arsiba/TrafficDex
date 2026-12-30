# Source and modifications

This GPL-3.0 derivative uses the CTG1, ITS-G5, UPER, CAM, MAPEM, SPATEM, BLE and USB implementation and Gradle scaffolding from [sascha8a/cits-to-go](https://github.com/sascha8a/cits-to-go/tree/3d7ed6eea0f7eac356b2476941a7c86716d46ada), with thanks to its authors and [OpenTrafficMap](https://opentrafficmap.org/). Original rights remain with their holders. No affiliation or endorsement.

Changes made 2026-12-30 include a standalone Android application, reduced build dependencies, receiver-only transport with diagnostic logging disabled, removal of packet injection from the command encoder, USB selection independent of PCAP and additional CAM dimensions and speed confidence. Upstream code retains its package. New collection and UI code is under io.github.trafficdex.app.

Model suggestions are based on reported observations in [V2AIX, Fig. 4](https://www.researchgate.net/publication/378971373_V2AIX_A_Multi-Modal_Real-World_Dataset_of_ETSI_ITS_V2X_Messages_in_Public_Road_Traffic). These historical examples are incomplete. All artwork is drawn by the app. No vehicle pictures or field recordings are bundled.
