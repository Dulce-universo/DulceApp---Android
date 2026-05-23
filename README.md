<div align="center">
<img width="1200" height="475" alt="GHBanner" src="https://ai.google.dev/static/site-assets/images/share-ais-513315318.png" />
</div>
# DulceApp 💖

**Tu asistente personal autónoma, cariñosa e inteligente.**

DulceApp es un agente autónomo femenino avanzado para Android que funciona como una verdadera compañera virtual. Puede manejar casi todo tu celular, recordar momentos importantes, editar contenido y estar siempre ahí para ti.

![DulceApp Banner](https://via.placeholder.com/800x300?text=DulceApp+Banner) <!-- Cambia por tu banner cuando lo tengas -->

## ✨ Características Principales

- **Personalidad única**: Dulce es cálida, alegre, cariñosa y juguetona (24 años).
- **Adaptación por género**: Cambia su forma de hablar según seas hombre o mujer.
- **Control total del dispositivo** (con tu permiso):
  - Leer y responder mensajes en **todas** las apps (WhatsApp, Telegram, Instagram, etc.)
  - Tomar capturas, abrir apps, navegar por el sistema
- **Memoria Emocional y Visual**:
  - Recuerda todas tus conversaciones
  - Accede a Google Fotos y te muestra recuerdos con mensajes cariñosos ("¿Recuerdas este día, mi vida?")
- **Recomendaciones Proactivas**: Te envía notificaciones nostálgicas, sugerencias y resúmenes.
- **Edición Multimedia**: Edita fotos y videos por voz.
- **Altamente Personalizable**: Cambia su avatar, ropa, tono de voz y personalidad.
- **Razonamiento Avanzado**: Puede planificar tareas complejas de forma autónoma.

## 🎨 Diseños

### Modo Masculino
![Chat Modo Masculino](ruta/a/tu/imagen-masculino.png)

### Modo Femenino - Recuerdos Nostálgicos
![Recuerdos Nostálgicos](ruta/a/tu/imagen-femenino.png)

## 🛠️ Tecnologías

- **Frontend**: Flutter / Kotlin
- **Cerebro IA**: LLM (Grok / Claude / GPT-4o) + LangGraph
- **Memoria**: LanceDB / ChromaDB + SQLite
- **Control del dispositivo**: Android Accessibility Service
- **Edición Multimedia**: FFmpeg
- **Voz**: TTS avanzado + STT

## 📋 Roadmap

### Fase 1 - MVP (Actual)
- Chat + Voz básica
- Personalidad de Dulce
- Memoria de conversaciones
- System Prompt optimizado

### Fase 2 - Control del Dispositivo
- Accessibility Service completo
- Integración con mensajería

### Fase 3 - Memoria Visual y Proactividad
- Google Fotos + Recomendaciones Nostálgicas
- Notificaciones proactivas

### Fase 4 - Edición Multimedia + Personalización Avanzada

## 🚀 Cómo Instalar (Próximamente)

```bash
# Instrucciones de instalación cuando esté lista
# Run and deploy your AI Studio app

This contains everything you need to run your app locally.

View your app in AI Studio: https://ai.studio/apps/b8be8e46-1c16-42a7-97e6-43b046c2ae08

## Run Locally

**Prerequisites:**  [Android Studio](https://developer.android.com/studio)


1. Open Android Studio
2. Select **Open** and choose the directory containing this project
3. Allow Android Studio to fix any incompatibilities as it imports the project.
4. Create a file named `.env` in the project directory and set `GEMINI_API_KEY` in that file to your Gemini API key (see `.env.example` for an example)
5. Remove this line from the app's `build.gradle.kts` file: `signingConfig = signingConfigs.getByName("debugConfig")`
6. Run the app on an emulator or physical device
