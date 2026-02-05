/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper;
/*     */ 
/*     */ import ar.com.synthesis.util.StringUtilities;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.vtolstore.ItemResponseVtolModeTrain;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.vtolstore.ResponseRestauranteModeTrain;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.vtolstore.ResponseVtolModeTrain;
/*     */ import com.synthesis.bridge.liverpool.bcore.helper.eic.helper.ConfiguratorHelperGSA;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.xml.helper.XMLSimulateVtolStoreConfigurator;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.text.SimpleDateFormat;
/*     */ import java.util.Calendar;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class SimulateResponseMessageHelper
/*     */ {
/*  29 */   private static final Logger logger = Logger.getLogger(SimulateResponseMessageHelper.class);
/*     */   
/*  31 */   private static SimulateResponseMessageHelper instance = null;
/*     */   
/*     */   private XMLSimulateVtolStoreConfigurator configurator;
/*     */   
/*     */   public static synchronized SimulateResponseMessageHelper getInstance() {
/*  36 */     if (instance == null) {
/*  37 */       instance = new SimulateResponseMessageHelper();
/*     */       
/*  39 */       XMLSimulateVtolStoreConfigurator config = new XMLSimulateVtolStoreConfigurator();
/*  40 */       String defaultFile = "../bridge-business-components-liverpool/src/main/config/vtolStoreSimulateMessage.xml";
/*  41 */       String configFile = System.getProperty("vtolStore.simulate.msg");
/*  42 */       if (configFile == null && 
/*  43 */         System.getProperty("appEnvType", "null").equals("test")) {
/*  44 */         configFile = System.getProperty("vtolStore.simulate.msg", "src/main/config/vtolStoreSimulateMessage.xml");
/*     */       }
/*     */       
/*  47 */       if (configFile == null) {
/*  48 */         configFile = defaultFile;
/*     */       }
/*  50 */       config.setConfiguratorPath(configFile);
/*  51 */       config.initialize();
/*     */       
/*  53 */       instance.setConfigurator(config);
/*     */     } 
/*  55 */     return instance;
/*     */   }
/*     */   
/*     */   public byte[] getResponse(byte[] message, Integer terminalNumber, Integer transactionNumber) {
/*  59 */     ByteArrayOutputStream _outputMessage = new ByteArrayOutputStream();
/*     */     try {
/*  61 */       byte[] buffer = new byte[1];
/*  62 */       System.arraycopy(message, 8, buffer, 0, 1);
/*  63 */       String code = PackUtil.getValueUnPack(buffer);
/*  64 */       int messageType = Integer.parseInt(code);
/*     */       
/*  66 */       buffer = new byte[12];
/*  67 */       System.arraycopy(message, 14, buffer, 0, 12);
/*  68 */       String account = PackUtil.getValueUnPack(buffer);
/*     */       
/*  70 */       if (this.configurator == null || this.configurator.modoEntrenamiento == null) {
/*  71 */         this.configurator = (XMLSimulateVtolStoreConfigurator)ConfiguratorHelperGSA.getInstance().getConfig("VTOL_STORE_SIMULATE");
/*     */       }
/*     */       
/*  74 */       List responsesVtol = this.configurator.modoEntrenamiento.getResponsesVtol();
/*     */       
/*  76 */       Iterator iResponsesVtol = responsesVtol.iterator();
/*     */       
/*  78 */       while (iResponsesVtol.hasNext()) {
/*     */         
/*  80 */         ResponseVtolModeTrain responseVtolModeTrain = iResponsesVtol.next();
/*     */         
/*  82 */         if (responseVtolModeTrain.getId() != null && responseVtolModeTrain.getId().intValue() == messageType) {
/*     */           
/*  84 */           _outputMessage.write(PackUtil.getPackedValue(terminalNumber.toString(), 2, true));
/*     */           
/*  86 */           _outputMessage.write("0".getBytes("UTF-8"));
/*     */ 
/*     */           
/*  89 */           String numeroTicket = "0";
/*  90 */           if (transactionNumber != null) {
/*  91 */             numeroTicket = transactionNumber.toString();
/*     */           }
/*     */           
/*  94 */           _outputMessage.write(
/*  95 */               PackUtil.getPackedValue("1" + StringUtilities.fillLeft(numeroTicket, '0', 4), 3, true));
/*     */ 
/*     */           
/*  98 */           _outputMessage.write(PackUtil.getPackedValue("1", 2, true));
/*     */           
/* 100 */           _outputMessage.write(PackUtil.getPackedValue(String.valueOf(responseVtolModeTrain.getId()), 1, true));
/*     */ 
/*     */           
/* 103 */           if (responseVtolModeTrain.getStatusCode().trim().equals("")) {
/* 104 */             _outputMessage.write(PackUtil.getPackedValue("01", 1, true));
/*     */           } else {
/* 106 */             _outputMessage.write(PackUtil.getPackedValue(responseVtolModeTrain.getStatusCode(), 1, true));
/*     */           } 
/*     */ 
/*     */           
/* 110 */           if (responseVtolModeTrain.getMonto().trim().equals("")) {
/* 111 */             _outputMessage.write(PackUtil.getPackedValue(StringUtilities.fillLeft("0", '0', 8), 4, true));
/*     */           } else {
/* 113 */             _outputMessage.write(PackUtil.getPackedValue(
/* 114 */                   StringUtilities.fillLeft(responseVtolModeTrain.getMonto(), '0', 8), 4, true));
/*     */           } 
/*     */           
/* 117 */           if (responseVtolModeTrain.getValorCheque() != null && 
/* 118 */             !responseVtolModeTrain.getValorCheque().trim().equals("")) {
/* 119 */             _outputMessage.write(PackUtil.getPackedValue(responseVtolModeTrain.getValorCheque(), 1, true));
/*     */           }
/*     */           
/* 122 */           if (messageType == 60) {
/* 123 */             _outputMessage.write(PackUtil.getPackedValue(StringUtilities.fillLeft("", '0', 24), 12, true));
/* 124 */           } else if (responseVtolModeTrain.getCuenta().trim().equals("")) {
/* 125 */             _outputMessage
/* 126 */               .write(PackUtil.getPackedValue(StringUtilities.fillLeft(account, '0', 24), 12, true));
/*     */           } else {
/* 128 */             _outputMessage.write(PackUtil.getPackedValue(
/* 129 */                   StringUtilities.fillLeft(responseVtolModeTrain.getCuenta(), '0', 24), 12, true));
/*     */           } 
/* 131 */           if ((responseVtolModeTrain.getValorCheque() == null || responseVtolModeTrain
/* 132 */             .getValorCheque().trim().equals("")) && 
/* 133 */             messageType != 60 && messageType != 93 && messageType != 95 && messageType != 96 && messageType != 72 && messageType != 74 && messageType != 89 && messageType != 16)
/*     */           {
/* 135 */             _outputMessage
/* 136 */               .write(PackUtil.getPackedValue(StringUtilities.fillLeft("1", '0', 24), 12, true));
/*     */           }
/*     */ 
/*     */ 
/*     */           
/* 141 */           if (messageType != 60 && messageType != 93 && messageType != 96 && messageType != 95 && messageType != 72 && messageType != 74 && messageType != 16)
/*     */           {
/* 143 */             _outputMessage.write(PackUtil.getPackedValue("01", 1, true));
/*     */           }
/* 145 */           if (messageType == 60) {
/* 146 */             _outputMessage.write(PackUtil.getPackedValue(StringUtilities.fillLeft("", '0', 4), 2, true));
/*     */ 
/*     */             
/* 149 */             _outputMessage.write("0000".getBytes("UTF-8"));
/*     */           } else {
/* 151 */             _outputMessage.write(PackUtil.getPackedValue("38", 1, true));
/*     */           } 
/*     */           
/* 154 */           if (messageType == 60) {
/* 155 */             _outputMessage.write(new byte[] { -16, -16, 64, -16, -16, -14, -11, -16, -16, -15, -11, -63, -41, -39, -42, -62, -63, -60, -63 });
/*     */ 
/*     */ 
/*     */             
/* 159 */             _outputMessage.write("                 ".getBytes("UTF-8"));
/* 160 */           } else if (responseVtolModeTrain.getPrintMessage().trim().equals("")) {
/* 161 */             _outputMessage.write(
/* 162 */                 StringUtilities.fillLeft("00 00000019        APROBADA           ", ' ', responseVtolModeTrain
/* 163 */                   .getLengthPrintMessage().intValue())
/* 164 */                 .getBytes("UTF-8"));
/*     */           } else {
/* 166 */             _outputMessage.write(
/* 167 */                 StringUtilities.fillLeft(responseVtolModeTrain.getPrintMessage(), ' ', responseVtolModeTrain
/* 168 */                   .getLengthPrintMessage().intValue())
/* 169 */                 .getBytes("UTF-8"));
/*     */           } 
/*     */           
/* 172 */           if ((messageType == 93 || messageType == 72 || messageType == 96) && responseVtolModeTrain
/* 173 */             .getItemsResponse() != null && responseVtolModeTrain
/* 174 */             .getItemsResponse().size() > 0) {
/* 175 */             SimpleDateFormat dateFormat = new SimpleDateFormat("yyyyMMdd");
/* 176 */             Calendar cal = Calendar.getInstance();
/* 177 */             cal.add(5, 10);
/*     */             
/* 179 */             Iterator iResponseVtolModeTrain = responseVtolModeTrain.getItemsResponse().iterator();
/*     */             
/* 181 */             String item = "";
/*     */             
/* 183 */             while (iResponseVtolModeTrain.hasNext()) {
/*     */               
/* 185 */               ItemResponseVtolModeTrain itemResponseVtolModeTrain = iResponseVtolModeTrain.next();
/*     */ 
/*     */               
/* 188 */               item = item + itemResponseVtolModeTrain.getSku() + itemResponseVtolModeTrain.getCantidadEntera() + itemResponseVtolModeTrain.getCantidadDecimal() + "1111" + dateFormat.format(cal.getTime());
/*     */             } 
/*     */             
/* 191 */             _outputMessage.write(PackUtil.getPackedValue(StringUtilities.fillRight(responseVtolModeTrain
/* 192 */                     .getNumeroEvento() + responseVtolModeTrain.getNumeroItems() + item, '0', 180), 90, true));
/*     */           
/*     */           }
/* 195 */           else if ((messageType == 95 || messageType == 74) && responseVtolModeTrain
/* 196 */             .getItemsResponse() != null && responseVtolModeTrain
/* 197 */             .getItemsResponse().size() > 0) {
/*     */             
/* 199 */             Iterator iResponseVtolModeTrain = responseVtolModeTrain.getItemsResponse().iterator();
/*     */             
/* 201 */             String item = "";
/*     */             
/* 203 */             while (iResponseVtolModeTrain.hasNext()) {
/*     */               
/* 205 */               ItemResponseVtolModeTrain itemResponseVtolModeTrain = iResponseVtolModeTrain.next();
/*     */ 
/*     */               
/* 208 */               item = item + itemResponseVtolModeTrain.getSku() + itemResponseVtolModeTrain.getCantidadEntera() + itemResponseVtolModeTrain.getCantidadDecimal() + itemResponseVtolModeTrain.getPrecio();
/*     */             } 
/*     */             
/* 211 */             _outputMessage.write(PackUtil.getPackedValue(
/* 212 */                   StringUtilities.fillRight(responseVtolModeTrain
/* 213 */                     .getTipoOrden() + responseVtolModeTrain.getNumeroEvento() + responseVtolModeTrain
/* 214 */                     .getNumeroEmple() + responseVtolModeTrain
/* 215 */                     .getNumeroItems() + item, '0', 180), 90, true));
/*     */ 
/*     */           
/*     */           }
/* 219 */           else if (messageType == 90) {
/*     */ 
/*     */ 
/*     */             
/* 223 */             String mesa = StringUtilities.fillLeft("", ' ', 32) + StringUtilities.fillRight(responseVtolModeTrain.getBeneficiario1(), ' ', 38) + StringUtilities.fillRight(responseVtolModeTrain.getBeneficiario2(), ' ', 38) + StringUtilities.fillRight("", ' ', 20);
/* 224 */             _outputMessage.write(mesa.getBytes("UTF-8"));
/* 225 */           } else if (messageType == 89) {
/* 226 */             _outputMessage.write("790000".getBytes("UTF-8"));
/*     */             
/* 228 */             Iterator iResponseVtolModeTrain = responseVtolModeTrain.getItemsResponse().iterator();
/*     */             
/* 230 */             while (iResponseVtolModeTrain.hasNext()) {
/*     */               
/* 232 */               ItemResponseVtolModeTrain itemResponseVtolModeTrain = iResponseVtolModeTrain.next();
/* 233 */               _outputMessage
/* 234 */                 .write(PackUtil.getPackedValue(itemResponseVtolModeTrain.getPrecio(), 6, true));
/* 235 */               _outputMessage.write(
/* 236 */                   PackUtil.getPackedValue(itemResponseVtolModeTrain.getCantidadEntera(), 2, true));
/* 237 */               _outputMessage.write(itemResponseVtolModeTrain
/* 238 */                   .getSku().getBytes("UTF-8"));
/* 239 */               _outputMessage.write(itemResponseVtolModeTrain.getDescripcion()
/* 240 */                   .getBytes("UTF-8"));
/*     */             } 
/* 242 */             _outputMessage.write(PackUtil.getPackedValue("02", 2, true));
/* 243 */             _outputMessage
/* 244 */               .write(StringUtilities.fillLeft("", ' ', 5).getBytes("UTF-8"));
/* 245 */             _outputMessage
/* 246 */               .write(PackUtil.getPackedValue(StringUtilities.fillRight("", '0', 180), 90, true));
/*     */           }
/* 248 */           else if (messageType == 60) {
/* 249 */             _outputMessage.write(new byte[] { -7 });
/* 250 */             _outputMessage.write(PackUtil.getPackedValue("41", 1, true));
/*     */             
/* 252 */             String campoUser = "0000000110000000011000550000000130000000012000000000012000111214000000015000000001500000000001400000000140000000013000000104000000001040000001000000000000000000";
/* 253 */             _outputMessage.write(
/* 254 */                 PackUtil.getPackedValue(StringUtilities.fillRight(campoUser, '0', 320), 160, true));
/*     */             
/* 256 */             _outputMessage.write("05".getBytes("UTF-8"));
/*     */             
/* 258 */             byte[] tagsEMV = { -30, 13, -97, 38, -97, 39, -97, 54, -107, -97, 16, -97, 55, -101, -118 };
/*     */ 
/*     */             
/* 261 */             _outputMessage.write(tagsEMV);
/*     */             
/* 263 */             String tagsEMVstr = StringUtilities.fillRight("", ' ', 240);
/*     */             
/* 265 */             String aditionalTags = StringUtilities.fillRight("! ER00002 10! ET00000 ! EW000000 ", ' ', 520) + "PP";
/*     */ 
/*     */             
/* 268 */             _outputMessage.write((tagsEMVstr + aditionalTags).getBytes("UTF-8"));
/*     */           } else {
/* 270 */             _outputMessage
/* 271 */               .write(StringUtilities.fillRight(responseVtolModeTrain.getOptionalData(), ' ', 171)
/* 272 */                 .getBytes("UTF-8"));
/*     */           } 
/*     */           
/* 275 */           return _outputMessage.toByteArray();
/*     */         } 
/*     */       } 
/* 278 */     } catch (Exception e) {
/* 279 */       logger.error("Error Simulate response: " + e, e);
/*     */     } 
/* 281 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   public ResponseRestauranteModeTrain getResponseRestaurante() {
/* 286 */     return this.configurator.modoEntrenamiento.getResponseRestaurante();
/*     */   }
/*     */   
/*     */   public void setConfigurator(XMLSimulateVtolStoreConfigurator configurator) {
/* 290 */     this.configurator = configurator;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\vtolstore\helper\SimulateResponseMessageHelper.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */