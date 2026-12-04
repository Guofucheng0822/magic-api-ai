import vue from '@vitejs/plugin-vue'
import viteSvgIcons from 'vite-plugin-svg-icons'
import path from 'path'
import pkg from './package.json'

export default {
    base: './',
    build: {
        // Single committed artifact path Maven packages via process-resources.
        // CI may skip npm (-Dskip.npm=true) and still ship this file.
        outDir: path.resolve(__dirname, '../main/resources/magic-editor/plugins'),
        emptyOutDir: false,
        minify: 'esbuild',
        cssCodeSplit: true,
        lib: {
            target: 'esnext',
            formats: ['iife'],
            entry: path.resolve(__dirname, 'src/index.js'),
            name: 'MagicAI',
            fileName: (format) => `magic-ai.${pkg.version}.${format}.js`
        },
        rollupOptions: {
            external: ['vue'],
            output: {
                globals: {
                    vue: 'Vue'
                }
            }
        }
    },
    plugins: [
        vue(),
        viteSvgIcons({
			iconDirs: [path.resolve(process.cwd(), 'src/icons')],
			symbolId: 'magic-ai-[name]'
		}),
    ]
}
